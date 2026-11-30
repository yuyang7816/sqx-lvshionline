package com.sqx.app.consulting.common.enums;

/**
 * 提现状态（withdrawStatus）
 */
public enum WithdrawStatus {

    PENDING(1, "待审核"),
    SUCCESS(2, "已到账"),
    REJECTED(3, "已驳回"),
    ;

    private final Integer code;
    private final String desc;

    WithdrawStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static WithdrawStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (WithdrawStatus item : values()) {
            if (item.code.equals(code)) {
                return item;
            }
        }
        return null;
    }
}
