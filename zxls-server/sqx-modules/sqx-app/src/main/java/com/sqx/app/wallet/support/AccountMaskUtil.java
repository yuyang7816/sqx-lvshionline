package com.sqx.app.wallet.support;

import org.apache.commons.lang3.StringUtils;

/**
 * 提现账号脱敏
 */
public final class AccountMaskUtil {

    private AccountMaskUtil() {
    }

    public static String mask(String accountNumber) {
        if (StringUtils.isBlank(accountNumber)) {
            return null;
        }
        String trimmed = accountNumber.trim();
        if (trimmed.length() <= 4) {
            return trimmed;
        }
        if (trimmed.length() <= 7) {
            return trimmed.substring(0, 1) + "****";
        }
        return trimmed.substring(0, 3) + "****" + trimmed.substring(trimmed.length() - 4);
    }
}
