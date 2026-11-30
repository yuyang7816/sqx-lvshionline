package com.sqx.common.pay.channel.ali;

import com.alipay.api.AlipayApiException;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.pay.domain.RefundRequest;
import com.sqx.common.pay.domain.UnifiedPayRequest;
import com.sqx.common.pay.enums.PayChannel;
import com.sqx.common.pay.enums.PayTradeType;
import com.sqx.common.pay.operation.IPayOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @author chengming
 * @since 2026/1/9
 */
@Slf4j
@Component
public class AliPayOperation implements IPayOperation {

    @Resource
    private AliPay aliPay;

    @Override
    public boolean support(String channel) {
        return Objects.equals(PayChannel.ALI.getValue(), channel);
    }

    @Override
    public String pay(UnifiedPayRequest request) throws WxPayException, AlipayApiException {
        String tradeType = StringUtils.defaultString(request.getTradeType());
        String amount = request.getAmount() == null ? null : request.getAmount().toPlainString();
        String subject = StringUtils.defaultIfBlank(request.getSubject(), "订单支付");

        // H5 / 小程序内选支付宝：走手机网站支付
        if (Objects.equals(PayTradeType.H5.getCode(), tradeType)
                || Objects.equals(PayTradeType.JSAPI.getCode(), tradeType)
                || Objects.equals("WAP", tradeType.toUpperCase())) {
            return aliPay.wapPay(request.getOrderNo(), amount, subject, request.getReturnUrl(), request.getNotifyUrl());
        }

        if (Objects.equals(PayTradeType.APP.getCode(), tradeType)) {
            return aliPay.appPay(request.getOrderNo(), amount, subject, request.getReturnUrl(), request.getNotifyUrl());
        }

        if (Objects.equals(PayTradeType.NATIVE.getCode(), tradeType)
                || Objects.equals("PAGE", tradeType.toUpperCase())) {
            return aliPay.pagePay(request.getOrderNo(), amount, subject, request.getReturnUrl(), request.getNotifyUrl(),
                    request.getQrPayMode(), request.getQrcodeWidth());
        }

        log.error("不支持的支付宝支付方式: {}", tradeType);
        throw new BizException("不支持的支付方式: " + tradeType);
    }

    @Override
    public String refund(RefundRequest request) throws AlipayApiException {
        return aliPay.refund(request.getOrderNo(), request.getRefundNo(),
                String.valueOf(request.getRefundAmount() != null ? request.getRefundAmount() : request.getAmount()),
                request.getReason());
    }
}
