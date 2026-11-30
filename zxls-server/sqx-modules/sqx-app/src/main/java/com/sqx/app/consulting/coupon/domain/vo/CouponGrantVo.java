package com.sqx.app.consulting.coupon.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理端发放优惠券出参（§6 管理端）
 */
@Data
public class CouponGrantVo {

    @Schema(description = "用户券ID")
    private Long couponUserId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "用户手机号")
    private String phone;

    @Schema(description = "优惠券名称")
    private String couponName;
}
