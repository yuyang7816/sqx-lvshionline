package com.sqx.app.vip.order.domain.enums;

import lombok.Getter;

/**
 * 会员订单状态
 */
@Getter
public enum VipOrderStatus {

    UNPAID(0, "待支付"),
    PAID(1, "已支付"),
    CANCELLED(2, "已取消");

    private final int code;
    private final String desc;

    VipOrderStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
