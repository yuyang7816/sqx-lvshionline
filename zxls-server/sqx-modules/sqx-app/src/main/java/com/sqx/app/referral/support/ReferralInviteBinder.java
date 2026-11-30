package com.sqx.app.referral.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.referral.constants.ReferralConstant;
import com.sqx.system.db.service.ISysConfigService;
import lombok.extern.slf4j.Slf4j;
import com.sqx.common.core.exception.BizException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * 注册时绑定一/二级邀请码与默认分佣比例
 */
@Slf4j
@Component
public class ReferralInviteBinder {

    @Resource
    private IUserService iUserService;
    @Resource
    private ISysConfigService iSysConfigService;

    /**
     * 填充新注册用户的邀请关系与默认比例（不落库，由调用方 save）
     */
    public void bindOnRegister(UserEntity userInfo, String inputInviteCode) {
        if (userInfo == null) {
            return;
        }
        String code = StringUtils.trimToNull(inputInviteCode);
        if (code == null) {
            code = readConfig(ReferralConstant.OFFICIAL_INVITATION_CODE, ReferralConstant.DEFAULT_OFFICIAL_CODE);
        }

        UserEntity first = findByInvitationCode(code);
        if (first != null) {
            userInfo.setSuperiorInvitationCode(first.getInvitationCode());
            if (StringUtils.isNotBlank(first.getSuperiorInvitationCode())
                    && !first.getSuperiorInvitationCode().equalsIgnoreCase(first.getInvitationCode())) {
                userInfo.setSecondInvitationCode(first.getSuperiorInvitationCode().trim());
            } else {
                userInfo.setSecondInvitationCode(null);
            }
        } else {
            // 官方码或无效码：仍写入一级邀请码字符串，便于追溯
            userInfo.setSuperiorInvitationCode(code);
            userInfo.setSecondInvitationCode(null);
        }

        userInfo.setZhiRate(readRate(ReferralConstant.FIRST_COMMISSION, ReferralConstant.DEFAULT_FIRST_RATE));
        userInfo.setFeiRate(readRate(ReferralConstant.SECOND_COMMISSION, ReferralConstant.DEFAULT_SECOND_RATE));
        userInfo.setInviteMoney(BigDecimal.ZERO);
    }

    /**
     * 管理端换绑上级邀请关系（不落库，由调用方 update）
     */
    public void rebindSuperior(UserEntity user, String inputInviteCode) {
        if (user == null || StringUtils.isBlank(inputInviteCode)) {
            return;
        }
        String code = inputInviteCode.trim();
        UserEntity first = findByInvitationCode(code);
        if (first != null) {
            if (Objects.equals(first.getUserId(), user.getUserId())) {
                throw new BizException("不能绑定自己的邀请码");
            }
            user.setSuperiorInvitationCode(first.getInvitationCode());
            if (StringUtils.isNotBlank(first.getSuperiorInvitationCode())
                    && !first.getSuperiorInvitationCode().equalsIgnoreCase(first.getInvitationCode())) {
                user.setSecondInvitationCode(first.getSuperiorInvitationCode().trim());
            } else {
                user.setSecondInvitationCode(null);
            }
        } else {
            user.setSuperiorInvitationCode(code);
            user.setSecondInvitationCode(null);
        }
    }

    private UserEntity findByInvitationCode(String code) {
        if (StringUtils.isBlank(code)) {
            return null;
        }
        return iUserService.getOne(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getInvitationCode, code.trim())
                .last("LIMIT 1"));
    }

    private BigDecimal readRate(String key, String defaultVal) {
        String raw = readConfig(key, defaultVal);
        try {
            return new BigDecimal(raw.trim());
        } catch (Exception e) {
            return new BigDecimal(defaultVal);
        }
    }

    private String readConfig(String key, String defaultVal) {
        try {
            String val = iSysConfigService.getConfigValue(key);
            if (StringUtils.isNotBlank(val)) {
                return val.trim();
            }
        } catch (Exception e) {
            log.warn("读取系统配置失败 key={}", key, e);
        }
        return defaultVal;
    }
}
