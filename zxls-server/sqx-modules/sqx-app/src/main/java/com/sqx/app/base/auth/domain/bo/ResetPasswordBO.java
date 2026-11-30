package com.sqx.app.base.auth.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author chengming
 * @since 2025/6/9
 */
@Data
public class ResetPasswordBO {

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "手机号（前端字段名）")
    private String phoneNo;

    @Schema(description = "验证码")
    private String code;

    @Schema(description = "验证码（前端字段名）")
    private String verifyCode;

    @Schema(description = "新密码")
    private String password;

    /** 兼容 phone / phoneNo 两种入参 */
    public String resolvePhone() {
        return phoneNo != null && !phoneNo.isEmpty() ? phoneNo : phone;
    }

    /** 兼容 code / verifyCode 两种入参 */
    public String resolveVerifyCode() {
        return verifyCode != null && !verifyCode.isEmpty() ? verifyCode : code;
    }
}
