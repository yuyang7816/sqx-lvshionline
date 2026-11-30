package com.sqx.app.consulting.coupon.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 我的优惠券分页（§4.7.1）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CouponMyPageBo extends PageParam {

    @Schema(description = "状态：0未使用 1已使用 2已过期 3已作废")
    private Integer status;
}
