package com.sqx.common.pay.channel.wechat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.binarywang.wxpay.bean.request.BaseWxPayRequest;
import com.github.binarywang.wxpay.bean.request.WxPayRefundRequest;
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderRequest;
import com.github.binarywang.wxpay.bean.result.WxPayRefundResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.sqx.common.core.exception.SqxException;
import com.sqx.common.pay.channel.wechat.domain.WxPayRequest;
import com.sqx.common.pay.channel.wechat.domain.WxRefundRequest;
import com.sqx.common.pay.channel.wechat.enums.WxTradeType;
import com.sqx.common.pay.channel.wechat.manager.WxPayServiceManager;
import com.sqx.common.pay.enums.PayTradeType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @author chengming
 * @since 2025/4/18
 */
@Slf4j
@Component
public class WechatPay {

    @Resource
    private WxPayServiceManager wxPayServiceManager;

    /**
     * 拉起微信支付
     */
    public String pay(WxTradeType tradeType, WxPayRequest request) throws WxPayException {
        if (StringUtils.isBlank(request.getAppId())) {
            throw new SqxException("微信支付 appId 未配置");
        }
        WxPayService wxPayService = wxPayServiceManager.getWxPayService(request.getAppId());
        WxPayUnifiedOrderRequest orderRequest = new WxPayUnifiedOrderRequest();
        orderRequest.setBody(StringUtils.defaultIfBlank(request.getSubject(), "订单支付"));
        orderRequest.setOutTradeNo(request.getOrderNo());
        orderRequest.setTotalFee(BaseWxPayRequest.yuanToFen(String.valueOf(request.getAmount())));
        orderRequest.setSpbillCreateIp(StringUtils.defaultIfBlank(request.getIp(), "127.0.0.1"));
        orderRequest.setNotifyUrl(request.getNotifyUrl());
        orderRequest.setTradeType(toWxApiTradeType(request.getTradeType()));
        orderRequest.setOpenid(request.getOpenId());

        // H5/MWEB 需要 scene_info
        if (Objects.equals(orderRequest.getTradeType(), "MWEB")) {
            orderRequest.setSceneInfo("{\"h5_info\":{\"type\":\"Wap\",\"wap_url\":\"https://pay.weixin.qq.com\",\"wap_name\":\"在线律师\"}}");
        }

        Object result = wxPayService.createOrder(orderRequest);
        return beanToJson(result);
    }

    /**
     * 关闭未支付预下单，便于用户取消后用同一商户订单号重新拉起
     */
    public void closeOrder(String appId, String outTradeNo) {
        if (StringUtils.isBlank(appId) || StringUtils.isBlank(outTradeNo)) {
            return;
        }
        try {
            WxPayService wxPayService = wxPayServiceManager.getWxPayService(appId);
            wxPayService.closeOrder(outTradeNo);
            log.info("关闭微信预支付单成功 outTradeNo={}", outTradeNo);
        } catch (Exception e) {
            log.warn("关闭微信预支付单失败(可忽略) outTradeNo={} msg={}", outTradeNo, e.getMessage());
        }
    }

    /**
     * 业务侧使用 H5，微信统一下单 API 要求 MWEB
     */
    private String toWxApiTradeType(String tradeType) {
        if (Objects.equals(tradeType, PayTradeType.H5.getCode()) || Objects.equals(tradeType, "MWEB")) {
            return "MWEB";
        }
        return StringUtils.defaultIfBlank(tradeType, PayTradeType.JSAPI.getCode());
    }

    private String beanToJson(Object obj) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            log.error("对象转 JSON 失败", e);
            throw new SqxException("支付参数生成失败", e);
        }
    }

    public String refund(WxRefundRequest request) throws WxPayException {
        WxPayService wxPayService = wxPayServiceManager.getWxPayService(request.getAppId());

        java.math.BigDecimal total = request.getAmount();
        java.math.BigDecimal refund = request.getRefundAmount() != null ? request.getRefundAmount() : request.getAmount();
        WxPayRefundRequest wxPayRefundRequest = WxPayRefundRequest.newBuilder()
                .outRefundNo(request.getRefundNo())
                .outTradeNo(request.getOrderNo())
                .refundFee(BaseWxPayRequest.yuan2Fen(refund))
                .totalFee(BaseWxPayRequest.yuan2Fen(total))
                .refundDesc(request.getReason())
                .build();

        WxPayRefundResult result = wxPayService.refund(wxPayRefundRequest);
        return result.getRefundId();
    }
}
