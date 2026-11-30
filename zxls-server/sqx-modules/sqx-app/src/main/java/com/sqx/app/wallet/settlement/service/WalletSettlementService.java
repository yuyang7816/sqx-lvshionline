package com.sqx.app.wallet.settlement.service;

import com.sqx.app.consulting.indent.domain.entity.Indent;

/**
 * 咨询订单完成后的钱包结算（§4.14.7）
 */
public interface WalletSettlementService {

    /**
     * 订单评价完成后，将律师应得收入计入钱包并写流水
     */
    void settleAfterEvaluate(Indent indent);
}
