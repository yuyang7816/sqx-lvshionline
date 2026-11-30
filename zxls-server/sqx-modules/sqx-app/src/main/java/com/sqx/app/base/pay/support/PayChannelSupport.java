package com.sqx.app.base.pay.support;

import com.sqx.app.base.constants.BaseConstant;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.pay.constants.PayConstant;
import com.sqx.common.pay.enums.PayChannel;
import com.sqx.common.pay.enums.PayConfigCache;
import com.sqx.common.pay.enums.PayTradeType;
import com.sqx.common.pay.support.PayConfigSupport;
import com.sqx.common.redis.utils.ConfigUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Objects;

/**
 * 支付渠道公共方法
 */
public final class PayChannelSupport {

    private static final String NOTIFY_URL = BaseConstant.BASE_APP_PREFIX + "/pay/notify/%s";

    private PayChannelSupport() {
    }

    public static boolean isWallet(String channel) {
        return Objects.equals(PayChannel.WALLET.getValue(), channel);
    }

    public static void rejectMock(String channel) {
        if (Objects.equals(PayChannel.MOCK.getValue(), channel)) {
            throw new BizException("不支持的支付渠道");
        }
    }

    public static String notifyUrl(String channel) {
        String domain = ConfigUtil.getConfigValue("sys_h5_domain");
        if (StringUtils.isBlank(domain)) {
            domain = "http://localhost:9139";
        }
        if (domain.endsWith("/")) {
            domain = domain.substring(0, domain.length() - 1);
        }
        return domain + String.format(NOTIFY_URL, channel);
    }

    public static String wxAppId(String tradeType) {
        return wxAppId(tradeType, null);
    }

    /**
     * @param wxScene ma=小程序 oa=公众号 app/h5
     */
    public static String wxAppId(String tradeType, String wxScene) {
        if ("oa".equalsIgnoreCase(wxScene) || "mp".equalsIgnoreCase(wxScene)) {
            return PayConfigSupport.get(PayConfigCache.WX_H5_APP_ID.getCode(),
                    PayConstant.Wx.User.MP_APP_ID_LEGACY);
        }
        if ("ma".equalsIgnoreCase(wxScene)) {
            return PayConfigSupport.get(PayConfigCache.WX_JSAPI_APP_ID.getCode(),
                    PayConstant.Wx.User.MA_APP_ID_LEGACY);
        }
        if (Objects.equals(tradeType, PayTradeType.JSAPI.getCode())) {
            return PayConfigSupport.get(PayConfigCache.WX_JSAPI_APP_ID.getCode(),
                    PayConstant.Wx.User.MA_APP_ID_LEGACY);
        }
        if (Objects.equals(tradeType, PayTradeType.H5.getCode())
                || Objects.equals(tradeType, "MWEB")) {
            return PayConfigSupport.get(PayConfigCache.WX_H5_APP_ID.getCode(),
                    PayConstant.Wx.User.MP_APP_ID_LEGACY);
        }
        if (Objects.equals(tradeType, PayTradeType.APP.getCode())) {
            return PayConfigSupport.get(PayConfigCache.WX_APP_ID.getCode(),
                    PayConstant.Wx.User.APP_ID_LEGACY);
        }
        return PayConfigSupport.get(PayConfigCache.WX_JSAPI_APP_ID.getCode(),
                PayConstant.Wx.User.MA_APP_ID_LEGACY);
    }

    public static String clientIp() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return "127.0.0.1";
        }
        HttpServletRequest request = attrs.getRequest();
        String ip = request.getHeader("X-Forwarded-For");
        if (StringUtils.isNotBlank(ip) && !"unknown".equalsIgnoreCase(ip)) {
            return ip.split(",")[0].trim();
        }
        ip = request.getHeader("X-Real-IP");
        if (StringUtils.isNotBlank(ip) && !"unknown".equalsIgnoreCase(ip)) {
            return ip.trim();
        }
        ip = request.getRemoteAddr();
        return StringUtils.isBlank(ip) ? "127.0.0.1" : ip;
    }

    public static String channelText(String channel) {
        if (isWallet(channel)) {
            return "零钱";
        }
        if (Objects.equals(PayChannel.WX.getValue(), channel)) {
            return "微信支付";
        }
        if (Objects.equals(PayChannel.ALI.getValue(), channel)) {
            return "支付宝";
        }
        return StringUtils.defaultString(channel);
    }
}
