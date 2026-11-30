package com.sqx.app.consulting.common.enums;

/**
 * 用户优惠券状态（couponStatus）
 */
public enum CouponStatus {

    UNUSED(0, "未使用"),
    USED(1, "已使用"),
    EXPIRED(2, "已过期"),
    VOIDED(3, "已作废"),
    ;

    private final Integer code;
    private final String desc;

    CouponStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static CouponStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (CouponStatus item : values()) {
            if (item.code.equals(code)) {
                return item;
            }
        }
        return null;
    }
}
