package com.sqx.app.consulting.common.enums;

/**
 * 咨询订单状态（orderStatus）
 */
public enum OrderStatus {

    UNPAID(0, "待付款"),
    PENDING_CONSULT(1, "待咨询"),
    CONSULTING(2, "咨询中"),
    PENDING_EVALUATE(3, "待评价"),
    COMPLETED(4, "已完成"),
    CANCELLED(5, "已取消"),
    REFUNDING(6, "退款中"),
    REFUNDED(7, "已退款"),
    ;

    private final Integer code;
    private final String desc;

    OrderStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static OrderStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (OrderStatus item : values()) {
            if (item.code.equals(code)) {
                return item;
            }
        }
        return null;
    }
}
