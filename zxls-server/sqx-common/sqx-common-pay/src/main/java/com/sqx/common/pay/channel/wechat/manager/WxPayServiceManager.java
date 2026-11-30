package com.sqx.common.pay.channel.wechat.manager;

import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.service.impl.WxPayServiceImpl;
import com.sqx.common.pay.channel.wechat.domain.WxPayConfig;
import com.sqx.common.pay.channel.wechat.service.WxPayConfigService;
import com.sqx.common.pay.constants.PayConstant;
import com.sqx.common.pay.enums.PayConfigCache;
import com.sqx.common.pay.support.PayConfigSupport;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author chengming
 * @since 2026/1/9
 */
@Slf4j
@Component
public class WxPayServiceManager {

    @Resource
    private WxPayConfigService wxPayConfigService;

    private final Map<String, WxPayService> wxPayServiceMap = new ConcurrentHashMap<>();

    public synchronized void initializeWxPayServices() {
        wxPayServiceMap.clear();
        List<WxPayConfig> wxPayConfigs = wxPayConfigService.getWxPayConfigs();

        for (WxPayConfig wxPayConfig : wxPayConfigs) {
            registerServiceIfPresent(wxPayConfig.getAppId(), "微信APP");
            registerServiceIfPresent(wxPayConfig.getH5AppId(), "H5/公众号");
            registerServiceIfPresent(wxPayConfig.getJsAppId(), "小程序/JSAPI");
        }

        log.info("已初始化 {} 个微信支付客户端", wxPayServiceMap.size());
    }

    private void registerServiceIfPresent(String appId, String desc) {
        if (StringUtils.isNotBlank(appId)) {
            WxPayService service = createWxPayService(appId);
            wxPayServiceMap.put(appId, service);
            log.info("注册微信支付客户端: {} (appId={})", desc, appId);
        }
    }

    private WxPayService createWxPayService(String appId) {
        com.github.binarywang.wxpay.config.WxPayConfig config = new com.github.binarywang.wxpay.config.WxPayConfig();

        String mchId = PayConfigSupport.get(PayConfigCache.WX_MCH_ID.getCode(), PayConstant.Wx.MCH_ID_LEGACY);
        String mchKey = PayConfigSupport.get(PayConfigCache.WX_MCH_KEY.getCode(), PayConstant.Wx.MCH_KEY_LEGACY);
        String keyPath = PayConfigSupport.get(PayConfigCache.WX_KEY_PATH.getCode(), PayConstant.Wx.KEY_PATH_LEGACY);

        config.setAppId(appId);
        config.setMchId(mchId);
        config.setMchKey(mchKey);
        if (StringUtils.isNotBlank(keyPath)) {
            config.setKeyPath(keyPath);
        }

        WxPayService service = new WxPayServiceImpl();
        service.setConfig(config);
        return service;
    }

    /**
     * 根据 appId 获取对应的微信支付客户端
     */
    public WxPayService getWxPayService(String appId) {
        if (StringUtils.isBlank(appId)) {
            throw new IllegalArgumentException("微信支付 appId 为空，请在系统配置中填写 pay_wx_jsapi_app_id / pay_wx_h5_app_id / pay_wx_app_id");
        }
        WxPayService service = wxPayServiceMap.get(appId);
        if (service == null) {
            // 配置可能在启动后才写入，按需重新初始化一次
            initializeWxPayServices();
            service = wxPayServiceMap.get(appId);
        }
        if (service == null) {
            throw new IllegalArgumentException("未找到 appId=" + appId + " 对应的微信支付客户端，请检查 pay_wx_* 配置是否与请求端一致");
        }
        return service;
    }
}
