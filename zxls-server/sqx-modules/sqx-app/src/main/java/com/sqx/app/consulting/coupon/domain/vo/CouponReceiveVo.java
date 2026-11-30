package com.sqx.app.consulting.coupon.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 领取优惠券出参（§4.7.3）
 */
@Data
public class CouponReceiveVo {

    @Schema(description = "用户券ID")
    private Long id;
}
