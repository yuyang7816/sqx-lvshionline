package com.sqx.app.base.pay.business.service.impl;

import com.sqx.app.base.pay.record.service.PayRecordService;
import com.sqx.app.consulting.indent.service.IndentBizService;
import com.sqx.app.vip.order.service.VipBizService;
import com.sqx.app.wallet.recharge.service.WalletRechargeService;
import com.sqx.common.pay.notify.IPayNotifyBusinessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author chengming
 * @since 2025/4/21
 *
 * 回调业务
 */
@Slf4j
@Service
public class PayNotifyBusinessServiceImpl implements IPayNotifyBusinessService {

    @Resource
    private VipBizService vipBizService;
    @Resource
    private IndentBizService indentBizService;
    @Resource
    private WalletRechargeService walletRechargeService;
    @Resource
    private PayRecordService payRecordService;

    @Override
    public void onPaymentSuccess(String channel, String outTradeNo, String tradeNo) {
        log.info("支付回调成功 channel={} outTradeNo={} tradeNo={}", channel, outTradeNo, tradeNo);
        if (vipBizService.tryOnPaymentSuccess(outTradeNo, tradeNo)) {
            return;
        }
        if (indentBizService.tryOnPaymentSuccess(outTradeNo, tradeNo)) {
            return;
        }
        if (walletRechargeService.tryOnPaymentSuccess(outTradeNo, tradeNo)) {
            return;
        }
        log.warn("支付回调未匹配到业务单 channel={} outTradeNo={}", channel, outTradeNo);
    }

    @Override
    public void onPaymentFailed(String channel, String outTradeNo, String tradeNo) {
        log.info("支付回调失败 channel={} outTradeNo={} tradeNo={}", channel, outTradeNo, tradeNo);
        payRecordService.markPayFail(outTradeNo);
    }
}
