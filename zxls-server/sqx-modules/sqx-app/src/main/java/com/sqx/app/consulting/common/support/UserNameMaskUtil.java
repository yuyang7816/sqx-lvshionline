package com.sqx.app.consulting.common.support;

import com.sqx.app.consulting.practitioner.support.PhoneMaskUtil;
import org.apache.commons.lang3.StringUtils;

/**
 * 用户昵称脱敏（评价列表等场景）
 */
public final class UserNameMaskUtil {

    private UserNameMaskUtil() {
    }

    /**
     * 有昵称则首字+**；无昵称则脱敏手机号
     */
    public static String mask(String userName, String phone) {
        if (StringUtils.isNotBlank(userName)) {
            if (userName.length() <= 1) {
                return userName + "*";
            }
            return userName.charAt(0) + "**";
        }
        return PhoneMaskUtil.mask(phone);
    }
}
