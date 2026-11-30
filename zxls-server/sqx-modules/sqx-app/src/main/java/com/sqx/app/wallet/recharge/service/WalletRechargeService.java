package com.sqx.app.wallet.recharge.service;

import com.sqx.app.wallet.recharge.domain.bo.WalletRechargeBo;
import com.sqx.app.wallet.recharge.domain.vo.WalletRechargeVo;

public interface WalletRechargeService {

    WalletRechargeVo createAndPay(WalletRechargeBo bo, Long userId);

    boolean tryOnPaymentSuccess(String orderNo, String tradeNo);
}
