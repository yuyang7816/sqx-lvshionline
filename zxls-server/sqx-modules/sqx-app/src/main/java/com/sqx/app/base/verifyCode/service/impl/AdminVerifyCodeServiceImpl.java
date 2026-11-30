package com.sqx.app.base.verifyCode.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.verifyCode.db.service.IVerifyCodeService;
import com.sqx.app.base.verifyCode.domain.bo.VerifyCodeAdminPageBo;
import com.sqx.app.base.verifyCode.domain.entity.VerifyCode;
import com.sqx.app.base.verifyCode.domain.vo.VerifyCodeAdminVo;
import com.sqx.app.base.verifyCode.service.AdminVerifyCodeService;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 管理端验证码服务实现
 */
@Service
public class AdminVerifyCodeServiceImpl implements AdminVerifyCodeService {

    @Resource
    private IVerifyCodeService iVerifyCodeService;

    @Override
    public IPage<VerifyCodeAdminVo> page(VerifyCodeAdminPageBo bo) {
        try {
            Page<VerifyCode> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
            LambdaQueryWrapper<VerifyCode> wrapper = new LambdaQueryWrapper<>();
            if (StringUtils.isNotBlank(bo.getPhone())) {
                wrapper.like(VerifyCode::getPhone, bo.getPhone().trim());
            }
            if (bo.getStatus() != null) {
                wrapper.eq(VerifyCode::getStatus, bo.getStatus());
            }
            wrapper.orderByDesc(VerifyCode::getCreateTime);

            IPage<VerifyCode> entityPage = iVerifyCodeService.page(page, wrapper);
            List<VerifyCodeAdminVo> vos = entityPage.getRecords().stream().map(entity -> {
                VerifyCodeAdminVo vo = new VerifyCodeAdminVo();
                BeanUtils.copyProperties(entity, vo);
                return vo;
            }).collect(Collectors.toList());
            return PageUtil.copyPage(entityPage, vos);
        } catch (Exception e) {
            throw new com.sqx.common.core.exception.BizException(
                    "验证码记录查询失败，请确认已执行库表迁移（verify_code.send_status 等字段）");
        }
    }
}
