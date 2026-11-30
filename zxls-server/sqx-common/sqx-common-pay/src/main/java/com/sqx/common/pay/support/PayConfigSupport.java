package com.sqx.common.pay.support;

import com.sqx.common.redis.utils.ConfigUtil;
import org.apache.commons.lang3.StringUtils;

/**
 * 支付配置读取：优先新键，兼容历史键
 */
public final class PayConfigSupport {

    private PayConfigSupport() {
    }

    public static String get(String primaryKey, String... legacyKeys) {
        String value = ConfigUtil.getConfigValue(primaryKey);
        if (StringUtils.isNotBlank(value)) {
            return value.trim();
        }
        if (legacyKeys != null) {
            for (String key : legacyKeys) {
                if (StringUtils.isBlank(key)) {
                    continue;
                }
                value = ConfigUtil.getConfigValue(key);
                if (StringUtils.isNotBlank(value)) {
                    return value.trim();
                }
            }
        }
        return null;
    }
}
