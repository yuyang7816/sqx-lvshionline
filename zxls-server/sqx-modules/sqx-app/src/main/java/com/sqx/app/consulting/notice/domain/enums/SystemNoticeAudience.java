package com.sqx.app.consulting.notice.domain.enums;

/**
 * 系统通知受众：用户端 / 律师端 / 两端可见
 */
public enum SystemNoticeAudience {

    USER,
    PRACTITIONER,
    BOTH;

    public static SystemNoticeAudience fromParam(String audience) {
        if (audience == null) {
            return null;
        }
        String v = audience.trim().toLowerCase();
        if ("practitioner".equals(v) || "doctor".equals(v)) {
            return PRACTITIONER;
        }
        if ("user".equals(v) || "client".equals(v)) {
            return USER;
        }
        if ("both".equals(v) || "all".equals(v)) {
            return BOTH;
        }
        return null;
    }
}
