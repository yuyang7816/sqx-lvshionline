package com.sqx.app.base.support;

import com.sqx.app.base.constants.SysConfigConstant;
import com.sqx.system.db.service.ISysConfigService;
import org.apache.commons.lang3.StringUtils;

/**
 * 订单支付超时、会员/优惠券临期天数：读 sys_config，缺省回退默认值。
 */
public final class BizTimeoutConfigSupport {

    public static final int DEFAULT_INDENT_PAY_EXPIRE_MINUTES = 30;
    public static final int DEFAULT_VIP_PAY_EXPIRE_MINUTES = 30;
    public static final int DEFAULT_VIP_EXPIRE_SOON_DAYS = 3;
    public static final int DEFAULT_COUPON_EXPIRE_SOON_DAYS = 3;

    private BizTimeoutConfigSupport() {
    }

    public static int indentPayExpireMinutes(ISysConfigService configService) {
        return readPositiveInt(configService, SysConfigConstant.Timeout.INDENT_PAY_EXPIRE_MINUTES,
                DEFAULT_INDENT_PAY_EXPIRE_MINUTES);
    }

    public static int vipPayExpireMinutes(ISysConfigService configService) {
        return readPositiveInt(configService, SysConfigConstant.Timeout.VIP_PAY_EXPIRE_MINUTES,
                DEFAULT_VIP_PAY_EXPIRE_MINUTES);
    }

    public static int vipExpireSoonDays(ISysConfigService configService) {
        return readPositiveInt(configService, SysConfigConstant.Timeout.VIP_EXPIRE_SOON_DAYS,
                DEFAULT_VIP_EXPIRE_SOON_DAYS);
    }

    public static int couponExpireSoonDays(ISysConfigService configService) {
        return readPositiveInt(configService, SysConfigConstant.Timeout.COUPON_EXPIRE_SOON_DAYS,
                DEFAULT_COUPON_EXPIRE_SOON_DAYS);
    }

    private static int readPositiveInt(ISysConfigService configService, String key, int fallback) {
        if (configService == null || StringUtils.isBlank(key)) {
            return fallback;
        }
        try {
            String raw = configService.getConfigValue(key);
            if (StringUtils.isBlank(raw)) {
                return fallback;
            }
            int value = Integer.parseInt(raw.trim());
            return value > 0 ? value : fallback;
        } catch (Exception ignored) {
            return fallback;
        }
    }
}
