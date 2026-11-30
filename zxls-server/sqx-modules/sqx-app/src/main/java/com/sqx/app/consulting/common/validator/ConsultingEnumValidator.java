package com.sqx.app.consulting.common.validator;

import com.sqx.app.consulting.common.enums.AuditStatus;
import com.sqx.app.consulting.common.enums.ConsultType;
import com.sqx.app.consulting.common.enums.CouponStatus;
import com.sqx.app.consulting.common.enums.MessageType;
import com.sqx.app.consulting.common.enums.OnlineStatus;
import com.sqx.app.consulting.common.enums.OrderStatus;
import com.sqx.app.consulting.common.enums.ShopState;
import com.sqx.app.consulting.common.enums.WithdrawStatus;

/**
 * 在线律师域枚举值校验器
 */
public final class ConsultingEnumValidator {

    private ConsultingEnumValidator() {
    }

    public static boolean isValidAuditStatus(Integer code) {
        return AuditStatus.fromCode(code) != null;
    }

    public static boolean isValidOrderStatus(Integer code) {
        return OrderStatus.fromCode(code) != null;
    }

    public static boolean isValidConsultType(Integer code) {
        return ConsultType.fromCode(code) != null;
    }

    public static boolean isValidCouponStatus(Integer code) {
        return CouponStatus.fromCode(code) != null;
    }

    public static boolean isValidWithdrawStatus(Integer code) {
        return WithdrawStatus.fromCode(code) != null;
    }

    public static boolean isValidMessageType(Integer code) {
        return MessageType.fromCode(code) != null;
    }

    public static boolean isValidOnlineStatus(Integer code) {
        return OnlineStatus.fromCode(code) != null;
    }

    public static boolean isValidShopState(Integer code) {
        return ShopState.fromCode(code) != null;
    }
}
