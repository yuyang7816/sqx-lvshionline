package com.sqx.app.wallet.pay;

import com.sqx.app.wallet.wallet.domain.entity.UserWallet;
import com.sqx.app.wallet.wallet.domain.vo.UserWalletVo;

import java.math.BigDecimal;

/**
 * 零钱余额扣减/入账
 */
public interface WalletBalancePayService {

    UserWallet ensureWallet(Long userId);

    UserWalletVo getWallet(Long userId);

    /** 扣减消费零钱，明细默认归用户明细 */
    void consume(Long userId, BigDecimal amount, int bizType, Long bizId, String title, String description);

    /** 扣减消费零钱，并指定明细角色（如律师买会员归律师明细） */
    void consume(Long userId, BigDecimal amount, int bizType, Long bizId, String title, String description,
                 int detailRole);

    /** 增加消费零钱（充值/退款回零钱），归用户明细 */
    void credit(Long userId, BigDecimal amount, int txType, int bizType, Long bizId, String title, String description);

    /** 增加律师收益（订单结算），归律师明细 */
    void creditIncome(Long userId, BigDecimal amount, int txType, int bizType, Long bizId, String title, String description);

    /** 扣减律师收益（提现），归律师明细 */
    void consumeIncome(Long userId, BigDecimal amount, int bizType, Long bizId, String title, String description);
}
