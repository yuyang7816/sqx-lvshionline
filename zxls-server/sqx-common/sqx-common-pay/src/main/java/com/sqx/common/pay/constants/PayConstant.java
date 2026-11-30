package com.sqx.common.pay.constants;

/**
 * 支付配置键（与 PayConfigCache / 管理端 sys_config 保持一致，并兼容历史键名）
 */
public interface PayConstant {

    interface Wx {
        /** 商户号（优先 pay_wx_mch_id，兼容 pay_wechat_mch_id） */
        String MCH_ID_LEGACY = "pay_wechat_mch_id";

        String MCH_KEY_LEGACY = "pay_wechat_mch_key";

        String KEY_PATH_LEGACY = "sys_wx_key_path";

        interface User {
            String APP_ID_LEGACY = "sys_wechat_app_appid";

            String MP_APP_ID_LEGACY = "sys_wechat_h5_appid";

            String MA_APP_ID_LEGACY = "sys_wechat_jsapi_appid";
        }
    }
}
