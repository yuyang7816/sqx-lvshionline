package com.sqx.app.consulting.common.enums;

/**
 * 会话消息类型（messageType）
 */
public enum MessageType {

    TEXT(1, "文本"),
    IMAGE(2, "图片"),
    VOICE(3, "语音"),
    SYSTEM(4, "系统提示"),
    PRESCRIPTION(5, "处方卡片"),
    ;

    private final Integer code;
    private final String desc;

    MessageType(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static MessageType fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (MessageType item : values()) {
            if (item.code.equals(code)) {
                return item;
            }
        }
        return null;
    }
}
