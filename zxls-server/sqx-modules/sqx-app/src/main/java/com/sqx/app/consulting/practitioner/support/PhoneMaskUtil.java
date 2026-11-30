package com.sqx.app.consulting.practitioner.support;

import org.apache.commons.lang3.StringUtils;

/**
 * 手机号脱敏
 */
public final class PhoneMaskUtil {

    private PhoneMaskUtil() {
    }

    public static String mask(String phone) {
        if (StringUtils.isBlank(phone)) {
            return null;
        }
        String trimmed = phone.trim();
        if (trimmed.length() < 7) {
            return trimmed;
        }
        return trimmed.substring(0, 3) + "****" + trimmed.substring(trimmed.length() - 4);
    }
}
