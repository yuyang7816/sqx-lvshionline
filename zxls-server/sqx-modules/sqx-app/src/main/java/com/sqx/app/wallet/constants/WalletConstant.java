package com.sqx.app.wallet.constants;

/**
 * 钱包模块配置键与业务常量
 */
public interface WalletConstant {

    /** 平台佣金比例（sys_config） */
    String PLATFORM_COMMISSION_RATE = "biz_platform_commission_rate";

    /** 默认平台佣金 10% */
    String DEFAULT_PLATFORM_COMMISSION_RATE = "0.10";

    /** 流水业务类型：会员购买 */
    int BIZ_TYPE_VIP = 1;

    /** 流水业务类型：零钱充值 */
    int BIZ_TYPE_RECHARGE = 8;

    /** 流水业务类型：咨询订单结算 */
    int BIZ_TYPE_ORDER = 2;

    /** 流水业务类型：退款 */
    int BIZ_TYPE_REFUND = 5;

    /** 流水业务类型：提现 */
    int BIZ_TYPE_WITHDRAW = 7;

    /** 流水业务类型：管理员调账 */
    int BIZ_TYPE_ADMIN_ADJUST = 9;

    /** 流水方向：收入 */
    int DIRECTION_IN = 1;

    /** 流水方向：支出 */
    int DIRECTION_OUT = 2;

    /** 流水类型：充值/收入 */
    int TX_TYPE_INCOME = 1;

    /** 流水类型：消费/支出 */
    int TX_TYPE_EXPENSE = 2;

    /** 流水类型：退款 */
    int TX_TYPE_REFUND = 3;

    /** 流水类型：管理员调账 */
    int TX_TYPE_ADMIN_ADJUST = 5;

    /** 流水状态：已完成 */
    int TX_STATUS_DONE = 2;

    /** 订单结算状态：未结算 */
    int SETTLEMENT_PENDING = 0;

    /** 订单结算状态：已结算 */
    int SETTLEMENT_DONE = 1;

    /** 提现账户：消费零钱 */
    int WALLET_TYPE_CONSUME = 1;

    /** 提现账户：律师收益 */
    int WALLET_TYPE_INCOME = 2;

    /** 明细角色：用户明细（充值/咨询支付/用户会员等） */
    int DETAIL_ROLE_USER = 1;

    /** 明细角色：律师明细（订单收益/律师会员消费/收益提现等） */
    int DETAIL_ROLE_PRACTITIONER = 2;
}
