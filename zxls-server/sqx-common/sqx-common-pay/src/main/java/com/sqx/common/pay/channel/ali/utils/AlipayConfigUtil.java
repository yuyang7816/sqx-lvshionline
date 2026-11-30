package com.sqx.common.pay.channel.ali.utils;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.AlipayConfig;
import com.alipay.api.AlipayConstants;
import com.alipay.api.DefaultAlipayClient;
import com.sqx.common.core.exception.SqxException;
import com.sqx.common.pay.channel.ali.constants.AlipayConstant;
import com.sqx.common.pay.channel.ali.enums.AliMode;
import com.sqx.common.pay.channel.ali.enums.AliSandbox;
import com.sqx.common.pay.enums.PayConfigCache;
import com.sqx.common.redis.utils.ConfigUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * @author chengming
 * @since 2025/4/18
 */
@Slf4j
public class AlipayConfigUtil {

    public static AlipayClient getAlipayClient() throws AlipayApiException {
        AlipayConfig config = new AlipayConfig();
        config.setFormat(AlipayConstants.FORMAT_JSON);
        config.setCharset(AlipayConstants.CHARSET_UTF8);
        config.setSignType(AlipayConstants.SIGN_TYPE_RSA2);

        boolean sandbox = isSandboxEnabled();
        config.setServerUrl(sandbox ? AlipayConstant.SANDBOX_SERVER_URL : AlipayConstant.SERVER_URL);

        String appId = resolveAppId(sandbox);
        String privateKey = trimCfg(PayConfigCache.ALI_PRIVATE_KEY.getCode());
        config.setAppId(appId);
        config.setPrivateKey(privateKey);

        String aliMode = trimCfg(PayConfigCache.ALI_MODE.getCode());
        if (StringUtils.isBlank(aliMode)) {
            aliMode = AliMode.PUBLIC_KEY.getCode();
        }
        if (Objects.equals(AliMode.PUBLIC_KEY.getCode(), aliMode)) {
            String publicKey = trimCfg(PayConfigCache.ALI_PUBLIC_KEY.getCode());
            if (StringUtils.isBlank(publicKey)) {
                throw new SqxException("支付宝公钥未配置(pay_ali_public_key)");
            }
            config.setAlipayPublicKey(publicKey);
        } else if (Objects.equals(AliMode.CERT.getCode(), aliMode)) {
            config.setAppCertPath(trimCfg(PayConfigCache.ALI_APP_CERT_PATH.getCode()));
            config.setAlipayPublicCertPath(trimCfg(PayConfigCache.ALI_ALIPAY_PUBLIC_CERT_PATH.getCode()));
            config.setRootCertPath(trimCfg(PayConfigCache.ALI_ROOT_CERT_PATH.getCode()));
        } else {
            log.error("支付宝支付模式配置错误, 当前配置: {}", aliMode);
            throw new SqxException("支付宝支付模式配置错误，请设置 pay_ali_mode=1(公钥) 或 2(证书)");
        }

        if (StringUtils.isBlank(appId)) {
            throw new SqxException(sandbox
                    ? "支付宝沙箱 AppID 未配置，请配置 pay_ali_sandbox_appid 或关闭沙箱(pay_ali_sandbox=2)"
                    : "支付宝 appId 未配置(pay_ali_appid)");
        }
        if (StringUtils.isBlank(privateKey)) {
            throw new SqxException("支付宝私钥未配置(pay_ali_private_key)");
        }

        log.info("支付宝客户端初始化 sandbox={} gateway={} appId={}",
                sandbox, config.getServerUrl(), maskAppId(appId));
        return new DefaultAlipayClient(config);
    }

    /**
     * 仅当明确配置为 1/true/yes/on 时开启沙箱；未配置或 2/false 均走正式环境。
     */
    public static boolean isSandboxEnabled() {
        String sandbox = trimCfg(PayConfigCache.ALI_SANDBOX.getCode());
        if (StringUtils.isBlank(sandbox)) {
            return false;
        }
        String v = sandbox.trim().toLowerCase();
        return Objects.equals(sandbox, AliSandbox.YES.getCode())
                || "true".equals(v)
                || "yes".equals(v)
                || "on".equals(v);
    }

    private static String resolveAppId(boolean sandbox) {
        if (sandbox) {
            String sandboxAppId = trimCfg(PayConfigCache.ALI_SANDBOX_APPID.getCode());
            if (StringUtils.isNotBlank(sandboxAppId)) {
                return sandboxAppId;
            }
        }
        return trimCfg(PayConfigCache.ALI_APPID.getCode());
    }

    private static String trimCfg(String key) {
        String value = ConfigUtil.getConfigValue(key);
        return value == null ? null : value.trim();
    }

    private static String maskAppId(String appId) {
        if (StringUtils.isBlank(appId) || appId.length() < 8) {
            return appId;
        }
        return appId.substring(0, 4) + "****" + appId.substring(appId.length() - 4);
    }

    /**
     * 支付宝 pageExecute 偶发返回含错误页的 HTML，提前识别避免前端直接跳转。
     */
    public static void assertPayHtmlOk(String body) {
        if (StringUtils.isBlank(body)) {
            throw new SqxException("支付宝未返回支付表单");
        }
        String lower = body.toLowerCase();
        if (lower.contains("invalid-app-id") || body.contains("无效的AppID") || body.contains("无效的AppId")) {
            boolean sandbox = isSandboxEnabled();
            throw new SqxException(sandbox
                    ? "支付宝 AppID 无效：当前为沙箱环境，请填写沙箱应用 AppID(pay_ali_sandbox_appid)，或将 pay_ali_sandbox 设为 2 使用正式 AppID"
                    : "支付宝 AppID 无效：请检查 pay_ali_appid 是否正确，且与密钥归属同一应用");
        }
        if (lower.contains("invalid-signature") || body.contains("验签") && body.contains("失败")) {
            throw new SqxException("支付宝验签失败：请检查公私钥是否匹配、是否去掉头尾和换行");
        }
    }
}
