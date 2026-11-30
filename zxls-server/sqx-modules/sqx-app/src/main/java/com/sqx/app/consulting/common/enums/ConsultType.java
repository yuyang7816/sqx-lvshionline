package com.sqx.app.consulting.common.enums;

/**
 * 咨询类型（consultType）
 */
public enum ConsultType {

    GRAPHIC(1, "图文咨询"),
    PHONE(2, "电话咨询"),
    ;

    private final Integer code;
    private final String desc;

    ConsultType(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static ConsultType fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ConsultType item : values()) {
            if (item.code.equals(code)) {
                return item;
            }
        }
        return null;
    }
}
