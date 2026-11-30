package com.sqx.app.consulting.coupon.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 下单可用券查询（§4.7.2）
 */
@Data
public class CouponAvailableBo {

    @Schema(description = "律师ID")
    private Long practitionerId;

    @Schema(description = "咨询类型：1图文 2电话")
    private Integer consultType;

    @Schema(description = "订单原价（用于门槛校验）")
    private BigDecimal originalAmount;
}
