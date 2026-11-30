package com.sqx.app.base.pay.refund.impl;

import com.sqx.app.base.pay.record.PayRecordConstant;
import com.sqx.app.base.pay.record.service.PayRecordService;
import com.sqx.app.base.pay.refund.ChannelRefundService;
import com.sqx.app.base.pay.support.PayChannelSupport;
import com.sqx.app.consulting.indent.domain.entity.Indent;
import com.sqx.app.wallet.constants.WalletConstant;
import com.sqx.app.wallet.pay.WalletBalancePayService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.pay.domain.RefundRequest;
import com.sqx.common.pay.enums.PayChannel;
import com.sqx.common.pay.service.IPayService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Slf4j
@Service
public class ChannelRefundServiceImpl implements ChannelRefundService {

    @Resource
    private IPayService iPayService;
    @Resource
    private WalletBalancePayService walletBalancePayService;
    @Resource
    private PayRecordService payRecordService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refundIndent(Indent indent) {
        BigDecimal amount = indent.getPayAmount() == null ? BigDecimal.ZERO : indent.getPayAmount();
        String refundNo = StringUtils.isNotBlank(indent.getRefundNo())
                ? indent.getRefundNo()
                : "R" + indent.getOrderNo();
        indent.setRefundNo(refundNo);
        indent.setRefundTime(LocalDateTime.now());

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            indent.setRefundTradeNo("ZERO");
            payRecordService.saveRefundSuccess(indent.getUserId(), PayRecordConstant.BIZ_INDENT, indent.getId(),
                    indent.getOrderNo(), refundNo, StringUtils.defaultIfBlank(indent.getPayChannel(), PayChannel.WALLET.getValue()),
                    amount, indent.getRefundTradeNo());
            return;
        }

        String channel = indent.getPayChannel();
        if (PayChannelSupport.isWallet(channel) || StringUtils.isBlank(channel)) {
            String useChannel = StringUtils.isBlank(channel) ? PayChannel.WALLET.getValue() : channel;
            walletBalancePayService.credit(indent.getUserId(), amount, WalletConstant.TX_TYPE_REFUND,
                    WalletConstant.BIZ_TYPE_REFUND, indent.getId(),
                    "咨询订单退款", "订单 " + indent.getOrderNo() + " 退回零钱");
            indent.setPayChannel(useChannel);
            indent.setRefundTradeNo("WALLET_" + refundNo);
            payRecordService.saveRefundSuccess(indent.getUserId(), PayRecordConstant.BIZ_INDENT, indent.getId(),
                    indent.getOrderNo(), refundNo, useChannel, amount, indent.getRefundTradeNo());
            return;
        }

        try {
            RefundRequest request = new RefundRequest();
            request.setChannel(channel);
            request.setOrderNo(indent.getOrderNo());
            request.setRefundNo(refundNo);
            request.setAmount(amount);
            request.setRefundAmount(amount);
            request.setReason(StringUtils.defaultIfBlank(indent.getRefundReason(), "用户申请退款"));
            request.setNotifyUrl(PayChannelSupport.notifyUrl(channel));
            if (Objects.equals(PayChannel.WX.getValue(), channel)) {
                request.setAppId(PayChannelSupport.wxAppId(indent.getPayTradeType()));
            }
            String tradeNo = iPayService.refund(request);
            indent.setRefundTradeNo(StringUtils.defaultIfBlank(tradeNo, refundNo));
            payRecordService.saveRefundSuccess(indent.getUserId(), PayRecordConstant.BIZ_INDENT, indent.getId(),
                    indent.getOrderNo(), refundNo, channel, amount, indent.getRefundTradeNo());
        } catch (Exception e) {
            log.error("渠道退款失败 orderNo={} channel={}", indent.getOrderNo(), channel, e);
            throw new BizException("渠道退款失败，请稍后重试");
        }
    }
}
