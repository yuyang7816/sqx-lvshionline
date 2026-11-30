package com.sqx.app.base.verifyCode.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.verifyCode.domain.bo.VerifyCodeAdminPageBo;
import com.sqx.app.base.verifyCode.domain.vo.VerifyCodeAdminVo;

/**
 * 管理端验证码服务
 */
public interface AdminVerifyCodeService {

    IPage<VerifyCodeAdminVo> page(VerifyCodeAdminPageBo bo);
}
