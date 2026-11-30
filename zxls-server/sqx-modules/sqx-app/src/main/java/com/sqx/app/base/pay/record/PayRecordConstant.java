package com.sqx.app.base.pay.record;

/**
 * 支付账本常量
 */
public interface PayRecordConstant {

    String BIZ_INDENT = "indent";
    String BIZ_VIP = "vip";
    String BIZ_RECHARGE = "recharge";

    int RECORD_PAY = 1;
    int RECORD_REFUND = 2;

    int STATUS_PENDING = 1;
    int STATUS_SUCCESS = 2;
    int STATUS_FAIL = 3;
}
