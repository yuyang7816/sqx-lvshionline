package com.sqx.app.consulting.coupon.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 管理端作废用户优惠券
 */
@Data
public class CouponUserVoidBo {

    @NotNull(message = "用户券ID不能为空")
    @Schema(description = "用户券ID")
    private Long id;

    @Schema(description = "作废原因")
    private String remark;
}
