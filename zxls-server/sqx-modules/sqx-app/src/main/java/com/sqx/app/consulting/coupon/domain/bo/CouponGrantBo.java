package com.sqx.app.consulting.coupon.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 管理端向用户发放优惠券（§6 管理端）
 */
@Data
public class CouponGrantBo {

    @NotNull(message = "模板ID不能为空")
    @Schema(description = "券模板ID")
    private Long templateId;

    @NotBlank(message = "用户手机号不能为空")
    @Schema(description = "用户手机号（业务键）")
    private String phone;
}
