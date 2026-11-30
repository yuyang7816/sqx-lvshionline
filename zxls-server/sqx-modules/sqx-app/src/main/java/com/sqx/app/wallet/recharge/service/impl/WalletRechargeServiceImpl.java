package com.sqx.app.wallet.recharge.service.impl;

import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.pay.enums.BusinessType;
import com.sqx.app.base.pay.record.PayRecordConstant;
import com.sqx.app.base.pay.record.domain.entity.PayRecord;
import com.sqx.app.base.pay.record.service.PayRecordService;
import com.sqx.app.base.pay.support.PayChannelSupport;
import com.sqx.app.wallet.constants.WalletConstant;
import com.sqx.app.wallet.pay.WalletBalancePayService;
import com.sqx.app.wallet.recharge.domain.bo.WalletRechargeBo;
import com.sqx.app.wallet.recharge.domain.vo.WalletRechargeVo;
import com.sqx.app.wallet.recharge.service.WalletRechargeService;
import com.sqx.app.consulting.notice.support.SystemNoticePublisher;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.pay.domain.UnifiedPayRequest;
import com.sqx.common.pay.enums.PayChannel;
import com.sqx.common.pay.service.IPayService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Objects;

@Slf4j
@Service
public class WalletRechargeServiceImpl implements WalletRechargeService {

    @Resource
    private IPayService iPayService;
    @Resource
    private PayRecordService payRecordService;
    @Resource
    private WalletBalancePayService walletBalancePayService;
    @Resource
    private SystemNoticePublisher systemNoticePublisher;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WalletRechargeVo createAndPay(WalletRechargeBo bo, Long userId) {
        if (bo.getAmount() == null || bo.getAmount().compareTo(BigDecimal.ZERO) <= 0
                || StringUtils.isBlank(bo.getChannel()) || StringUtils.isBlank(bo.getTradeType())) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        PayChannelSupport.rejectMock(bo.getChannel());
        if (PayChannelSupport.isWallet(bo.getChannel())) {
            throw new BizException("充值请使用微信或支付宝");
        }
        PayChannel.fromCode(bo.getChannel());
        if (Objects.equals(bo.getChannel(), PayChannel.WX.getValue())
                && "JSAPI".equals(bo.getTradeType()) && StringUtils.isBlank(bo.getOpenId())) {
            throw new BizException("微信支付缺少 openId");
        }

        String orderNo = GenUtil.genOrderNo();
        payRecordService.createOrUpdatePendingPay(userId, PayRecordConstant.BIZ_RECHARGE, null, orderNo,
                bo.getChannel(), bo.getTradeType(), bo.getAmount());

        WalletRechargeVo vo = new WalletRechargeVo();
        vo.setOrderNo(orderNo);
        vo.setAmount(bo.getAmount());
        try {
            UnifiedPayRequest.UnifiedPayRequestBuilder builder = UnifiedPayRequest.builder()
                    .orderNo(orderNo)
                    .tradeType(bo.getTradeType())
                    .amount(bo.getAmount())
                    .channel(bo.getChannel())
                    .returnUrl(StringUtils.defaultString(bo.getRedirectUri()))
                    .clientIp(PayChannelSupport.clientIp())
                    .openId(bo.getOpenId())
                    .notifyUrl(PayChannelSupport.notifyUrl(bo.getChannel()))
                    .subject(BusinessType.WALLET_RECHARGE.getDesc());
            if (Objects.equals(bo.getChannel(), PayChannel.WX.getValue())) {
                builder.appId(PayChannelSupport.wxAppId(bo.getTradeType(), bo.getWxScene()));
            }
            UnifiedPayRequest request = builder.build();
            vo.setPayPayload(iPayService.unifiedPay(request));
        } catch (BizException e) {
            payRecordService.markPayFail(orderNo);
            throw e;
        } catch (Exception e) {
            payRecordService.markPayFail(orderNo);
            log.error("零钱充值拉起支付失败 orderNo={}", orderNo, e);
            String tip = e.getMessage();
            if (StringUtils.isNotBlank(tip) && tip.length() < 120) {
                throw new BizException("支付失败: " + tip);
            }
            throw new BizException("支付失败");
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean tryOnPaymentSuccess(String orderNo, String tradeNo) {
        PayRecord record = payRecordService.findPendingRecharge(orderNo);
        if (record == null) {
            return false;
        }
        if (Objects.equals(record.getStatus(), PayRecordConstant.STATUS_SUCCESS)) {
            return true;
        }
        if (!Objects.equals(record.getStatus(), PayRecordConstant.STATUS_PENDING)) {
            return true;
        }
        walletBalancePayService.credit(record.getUserId(), record.getAmount(), WalletConstant.TX_TYPE_INCOME,
                WalletConstant.BIZ_TYPE_RECHARGE, record.getId(),
                "零钱充值", "充值单 " + orderNo);
        payRecordService.markPaySuccess(orderNo, record.getChannel(), tradeNo);
        systemNoticePublisher.notifyRechargeSuccess(record.getUserId(), record.getAmount(), record.getId());
        log.info("零钱充值成功 orderNo={} tradeNo={} userId={}", orderNo, tradeNo, record.getUserId());
        return true;
    }
}
