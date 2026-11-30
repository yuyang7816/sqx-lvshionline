package com.sqx.common.pay.channel.wechat.service;

import com.sqx.common.pay.channel.wechat.domain.WxPayConfig;
import com.sqx.common.pay.constants.PayConstant;
import com.sqx.common.pay.enums.PayConfigCache;
import com.sqx.common.pay.support.PayConfigSupport;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author chengming
 * @since 2026/1/9
 */
@Service
public class WxPayConfigService {

    public List<WxPayConfig> getWxPayConfigs() {
        String mchId = PayConfigSupport.get(PayConfigCache.WX_MCH_ID.getCode(), PayConstant.Wx.MCH_ID_LEGACY);
        String mchKey = PayConfigSupport.get(PayConfigCache.WX_MCH_KEY.getCode(), PayConstant.Wx.MCH_KEY_LEGACY);
        String keyPath = PayConfigSupport.get(PayConfigCache.WX_KEY_PATH.getCode(), PayConstant.Wx.KEY_PATH_LEGACY);

        WxPayConfig wxPayConfig = new WxPayConfig();
        wxPayConfig.setAppId(PayConfigSupport.get(PayConfigCache.WX_APP_ID.getCode(), PayConstant.Wx.User.APP_ID_LEGACY));
        wxPayConfig.setJsAppId(PayConfigSupport.get(PayConfigCache.WX_JSAPI_APP_ID.getCode(), PayConstant.Wx.User.MA_APP_ID_LEGACY));
        wxPayConfig.setH5AppId(PayConfigSupport.get(PayConfigCache.WX_H5_APP_ID.getCode(), PayConstant.Wx.User.MP_APP_ID_LEGACY));
        wxPayConfig.setMchId(mchId);
        wxPayConfig.setMchKey(mchKey);
        wxPayConfig.setKeyPath(keyPath);

        List<WxPayConfig> wxPayConfigs = new ArrayList<>();
        wxPayConfigs.add(wxPayConfig);
        return wxPayConfigs;
    }
}
