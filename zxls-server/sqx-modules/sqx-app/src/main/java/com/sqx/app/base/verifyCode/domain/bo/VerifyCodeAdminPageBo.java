package com.sqx.app.base.verifyCode.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理端验证码分页
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class VerifyCodeAdminPageBo extends PageParam {

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "状态 1未使用 2已使用")
    private Integer status;
}
