package com.sqx.app.consulting.common.enums;

/**
 * 律师入驻审核状态（auditStatus）
 */
public enum AuditStatus {

    NOT_APPLIED(0, "未申请"),
    PENDING(1, "审核中"),
    APPROVED(2, "已通过"),
    REJECTED(3, "已拒绝"),
    ;

    private final Integer code;
    private final String desc;

    AuditStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static AuditStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (AuditStatus item : values()) {
            if (item.code.equals(code)) {
                return item;
            }
        }
        return null;
    }
}
