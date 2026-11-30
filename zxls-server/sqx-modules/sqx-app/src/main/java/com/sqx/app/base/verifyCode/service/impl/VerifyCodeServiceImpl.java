package com.sqx.app.base.verifyCode.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.sqx.app.base.template.service.SmsTemplateService;
import com.sqx.app.base.verifyCode.constans.VerifyCodeConstant;
import com.sqx.app.base.verifyCode.db.service.IVerifyCodeService;
import com.sqx.app.base.verifyCode.domain.entity.VerifyCode;
import com.sqx.app.base.verifyCode.service.VerifyCodeService;
import com.sqx.app.base.enums.AppError;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.redis.utils.ConfigUtil;
import com.sqx.common.redis.utils.RedisUtil;
import com.sqx.common.sms.SmsService;
import com.sqx.common.mail.service.IMailService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 验证码 服务实现类
 *
 * @author sqx
 * @since 2025-04-22 15:31:50
 */
@Slf4j
@Service
public class VerifyCodeServiceImpl implements VerifyCodeService {

    private static final int SEND_STATUS_SUCCESS = 1;
    private static final int SEND_STATUS_FAIL = 2;

    @Autowired
    private IVerifyCodeService iVerifyCodeService;
    @Autowired
    private IMailService mailService;
    @Autowired
    private SmsService smsService;
    @Autowired
    private SmsTemplateService smsTemplateService;

    @Override
    public Boolean verify(String phone, String code) {
        String key = VerifyCodeConstant.CACHE_KEY + phone;
        if (!RedisUtil.hasKey(key)) {
            return false;
        }

        String cacheCode = RedisUtil.getCacheObject(key);
        if (!Objects.equals(cacheCode, code)) {
            return false;
        }

        RedisUtil.deleteObject(key);

        iVerifyCodeService.update(new VerifyCode(), new LambdaUpdateWrapper<VerifyCode>()
                .eq(VerifyCode::getPhone, phone)
                .eq(VerifyCode::getCode,cacheCode)
                .set(VerifyCode::getStatus, 2)
        );

        return true;
    }

    @Override
    public VerifyCode sendPhoneCode(String phone, String bizCode) {
        validatePhone(phone);
        if (StringUtils.isBlank(bizCode)) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        String code = createRandomCode();
        String content = getContent(code, bizCode);

        VerifyCode verifyCode = new VerifyCode();
        verifyCode.setPhone(phone);
        verifyCode.setCode(code);
        verifyCode.setBizCode(bizCode);
        verifyCode.setStatus(1);
        verifyCode.setSendStatus(SEND_STATUS_SUCCESS);
        verifyCode.setExpireTime(LocalDateTime.now().plusMinutes(10));
        iVerifyCodeService.save(verifyCode);

        try {
            smsService.sendSms(phone, content);
        } catch (Exception e) {
            String failReason = StringUtils.left(e.getMessage(), 255);
            log.warn("短信验证码发送失败 phone={} bizCode={} reason={}", phone, bizCode, failReason, e);
            iVerifyCodeService.update(new VerifyCode(), new LambdaUpdateWrapper<VerifyCode>()
                    .eq(VerifyCode::getId, verifyCode.getId())
                    .set(VerifyCode::getSendStatus, SEND_STATUS_FAIL)
                    .set(VerifyCode::getFailReason, failReason));
            verifyCode.setSendStatus(SEND_STATUS_FAIL);
            verifyCode.setFailReason(failReason);
            throw e;
        }

        if (RedisUtil.hasKey(VerifyCodeConstant.CACHE_KEY + phone)) {
            RedisUtil.deleteObject(VerifyCodeConstant.CACHE_KEY + phone);
        }
        RedisUtil.setCacheObject(VerifyCodeConstant.CACHE_KEY + phone, code, Duration.ofMinutes(10));
        return verifyCode;
    }

    @Override
    public VerifyCode sendMailCode(String email, String bizCode) {
        String subject = ConfigUtil.getConfigValue("sys_server_name");

        String code = createRandomCode();
        String content = getContent(code, bizCode);
        mailService.sendSimpleMail(email, subject, content);

        // 放入缓存
        if (RedisUtil.hasKey(VerifyCodeConstant.CACHE_KEY + email)) {
            RedisUtil.deleteObject(VerifyCodeConstant.CACHE_KEY + email);
        }

        RedisUtil.setCacheObject(VerifyCodeConstant.CACHE_KEY + email, code, Duration.ofMinutes(10));

        // 保存验证码
        VerifyCode verifyCode = new VerifyCode();
        verifyCode.setPhone(email);
        verifyCode.setCode(code);
        verifyCode.setBizCode(bizCode);
        verifyCode.setStatus(1);
        verifyCode.setSendStatus(SEND_STATUS_SUCCESS);
        verifyCode.setExpireTime(LocalDateTime.now().plusMinutes(10));
        iVerifyCodeService.save(verifyCode);

        return verifyCode;
    }

    /**
     * 根据业务代码获取验证码内容
     * @param bizCode
     * @return
     */
    private String getContent(String code, String bizCode) {
        String serverName = ConfigUtil.getConfigValue("sys_server_name");
        String content;

        String contentTemplate = smsTemplateService.getContentByBizCode(bizCode);
        content = String.format(contentTemplate, serverName, code);

        return content;
    }

    private String createRandomCode() {
        int anInt = ThreadLocalRandom.current().nextInt(100000, 1000000);
        return String.valueOf(anInt);
    }

    private void validatePhone(String phone) {
        if (StringUtils.isBlank(phone) || !phone.matches("^1[3-9]\\d{9}$")) {
            throw new BizException(AppError.INVALID_PHONE);
        }
    }
}
