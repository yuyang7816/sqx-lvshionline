package com.sqx.app.referral.constants;

/**
 * @author chengming
 * @since 2026/2/6
 */
public interface ReferralConstant {

    /** 官方邀请码 */
    String OFFICIAL_INVITATION_CODE = "official_invitation_code";
    /** 一级分佣比例默认值 */
    String FIRST_COMMISSION = "first_commission";
    /** 二级分佣比例默认值 */
    String SECOND_COMMISSION = "second_commission";

    String DEFAULT_OFFICIAL_CODE = "OFFICIAL";
    String DEFAULT_FIRST_RATE = "0.1000";
    String DEFAULT_SECOND_RATE = "0.0500";

    /** 佣金来源：咨询订单 */
    int SOURCE_INDENT = 1;
    /** 佣金来源：会员订单 */
    int SOURCE_VIP = 2;

    /** 一级分佣 */
    int LEVEL_FIRST = 1;
    /** 二级分佣 */
    int LEVEL_SECOND = 2;

    interface withdraw {
        /**
         * 最大提现金额
         */
        String SYS_WITHDRAW_MAX = "sys_withdraw_max";

        /**
         * 最小提现金额
         */
        String SYS_WITHDRAW_MIN = "sys_withdraw_min";

        /**
         * 提现费率
         */
        String SYS_WITHDRAW_RATE = "sys_withdraw_rate";
    }

}
