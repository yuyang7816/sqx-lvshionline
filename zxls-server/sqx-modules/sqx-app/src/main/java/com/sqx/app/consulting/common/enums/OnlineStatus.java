package com.sqx.app.consulting.common.enums;

/**
 * 律师在线状态（onlineStatus，与 shopState 同义：0 离线 / 1 在线）
 */
public enum OnlineStatus {

    OFFLINE(0, "离线"),
    ONLINE(1, "在线"),
    ;

    private final Integer code;
    private final String desc;

    OnlineStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static OnlineStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (OnlineStatus item : values()) {
            if (item.code.equals(code)) {
                return item;
            }
        }
        return null;
    }
}
