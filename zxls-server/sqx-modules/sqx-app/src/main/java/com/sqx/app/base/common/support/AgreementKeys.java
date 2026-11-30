package com.sqx.app.base.common.support;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 协议 param_key 常量与历史别名映射。
 * 正文与展示标题一律读 sys_config，禁止在代码中写死协议内容。
 */
public final class AgreementKeys {

    public static final String ABOUT_KEY = "app_about_content";
    public static final String USER_SERVICE = "app_user_service_agreement";
    /** 兼容历史/审计用短 key */
    public static final String USER_SERVICE_ALIAS = "app_user_agreement";
    public static final String USER_PAYMENT = "app_user_payment_agreement";
    public static final String MEMBER_SERVICE = "app_member_service_agreement";
    /** 兼容历史会员协议 key */
    public static final String MEMBER_SERVICE_ALIAS = "vip_service_agreement";
    public static final String MEMBER_CANCEL = "app_member_cancel_agreement";
    public static final String PRIVACY = "app_privacy_policy";
    public static final String INFORMED_CONSENT = "app_informed_consent";
    public static final String PRACTITIONER_SERVICE = "app_practitioner_service_agreement";
    public static final String USER_CANCEL = "app_user_cancel_agreement";

    public static final String PARAM_TYPE = "agreement";

    private static final Map<String, String> ALIASES;

    static {
        Map<String, String> map = new LinkedHashMap<>();
        map.put(USER_SERVICE_ALIAS, USER_SERVICE);
        map.put(MEMBER_SERVICE_ALIAS, MEMBER_SERVICE);
        ALIASES = Collections.unmodifiableMap(map);
    }

    private AgreementKeys() {
    }

    /** 将历史别名归一为正式 param_key */
    public static String resolveKey(String type) {
        if (type == null) {
            return null;
        }
        return ALIASES.getOrDefault(type, type);
    }
}
