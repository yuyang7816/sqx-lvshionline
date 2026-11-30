package com.sqx.app.consulting.common.enums;

/**
 * 店铺/接单状态（shopState，与 onlineStatus 同义：0 离线 / 1 在线）
 */
public enum ShopState {

    OFFLINE(0, "离线"),
    ONLINE(1, "在线"),
    ;

    private final Integer code;
    private final String desc;

    ShopState(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static ShopState fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ShopState item : values()) {
            if (item.code.equals(code)) {
                return item;
            }
        }
        return null;
    }

    /**
     * shopState 与 onlineStatus 值域一致，可互相转换。
     */
    public OnlineStatus toOnlineStatus() {
        return OnlineStatus.fromCode(code);
    }
}
