package com.sqx.app.consulting.common.enums;

import com.sqx.common.core.enums.IErrorCode;

/**
 * 在线律师业务错误码（附录 B）
 */
public enum ConsultingBizError implements IErrorCode {

    CANNOT_BOOK_SELF(10001, "不能预约自己"),
    SLOT_UNAVAILABLE(10002, "时段不可约"),
    COUPON_UNAVAILABLE(10003, "优惠券不可用"),
    ORDER_STATUS_NOT_ALLOWED(10004, "订单状态不允许此操作"),
    NOT_CERTIFIED_PRACTITIONER(10005, "您还不是入驻通过律师"),
    INSUFFICIENT_BALANCE(10006, "余额不足"),
    WITHDRAW_BELOW_MIN(10007, "低于最低提现额"),
    SESSION_ENDED(10008, "会话已结束，无法发送"),
    DUPLICATE_EVALUATE(10009, "请勿重复评价"),
    DUPLICATE_APPLY(10010, "入驻审核中，请勿重复提交"),
    ;

    private final Integer code;
    private final String message;

    ConsultingBizError(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public Integer getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
