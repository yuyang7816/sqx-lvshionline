package com.sqx.app.base.index.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 我的页统计数据
 */
@Data
public class MyDataVo {

    @Schema(description = "我的关注数")
    private Long followCount;

    @Schema(description = "我的咨询/有效订单数")
    private Long orderCount;

    @Schema(description = "可用优惠券数")
    private Long couponCount;
}
