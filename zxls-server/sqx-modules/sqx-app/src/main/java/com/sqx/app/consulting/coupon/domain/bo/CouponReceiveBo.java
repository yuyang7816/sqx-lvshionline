package com.sqx.app.consulting.coupon.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 领取优惠券（§4.7.3）
 */
@Data
public class CouponReceiveBo {

    @Schema(description = "券模板ID")
    private Long couponTemplateId;
}
