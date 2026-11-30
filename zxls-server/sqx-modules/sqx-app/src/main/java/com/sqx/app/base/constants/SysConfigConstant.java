package com.sqx.app.base.constants;

/**
 * @author chengming
 * @since 2025/12/19
 */
public interface SysConfigConstant {

    /**
     * 系统配置
     */
    interface Sys {
        /**
         * 用户端小程序appid
         */
        String SYS_USER_MA_APPID = "sys_wechat_jsapi_appid";

        /**
         * 用户端小程序secret
         */
        String SYS_USER_MA_SECRET = "sys_user_ma_secret";

        /**
         * 用户端公众号/H5 appid（与支付 sys_wechat_h5_appid 一致）
         */
        String SYS_USER_MP_APPID = "sys_wechat_h5_appid";

        /**
         * 用户端公众号/H5 secret（OAuth 换 openId）
         */
        String SYS_USER_MP_SECRET = "sys_wechat_h5_secret";

        /**
         * h5服务域名配置
         */
        String SYS_H5_DOMAIN = "sys_h5_domain";
    }

    /**
     * 协议富文本（sys_config.param_key；标题=remark，正文=param_value）
     */
    interface Agreement {
        /** 在线律师平台服务协议（律师入驻） */
        String PRACTITIONER_SERVICE = "app_practitioner_service_agreement";
        String USER_SERVICE = "app_user_service_agreement";
        String USER_PAYMENT = "app_user_payment_agreement";
        String MEMBER_SERVICE = "app_member_service_agreement";
        String MEMBER_CANCEL = "app_member_cancel_agreement";
        String PRIVACY = "app_privacy_policy";
        String INFORMED_CONSENT = "app_informed_consent";
        String USER_CANCEL = "app_user_cancel_agreement";
        String ABOUT = "app_about_content";
    }

    /**
     * 律师报价上下限（sys_config.param_key）
     */
    interface Price {
        String GRAPHIC_MIN = "biz_graphic_price_min";
        String GRAPHIC_MAX = "biz_graphic_price_max";
        String PHONE_MIN = "biz_phone_price_min";
        String PHONE_MAX = "biz_phone_price_max";
    }

    /**
     * 订单超时 / 会员临期（sys_config.param_key）
     */
    interface Timeout {
        /** 咨询订单待支付超时（分钟） */
        String INDENT_PAY_EXPIRE_MINUTES = "biz_indent_pay_expire_minutes";
        /** 会员订单待支付超时（分钟） */
        String VIP_PAY_EXPIRE_MINUTES = "biz_vip_pay_expire_minutes";
        /** 会员临期提醒提前天数 */
        String VIP_EXPIRE_SOON_DAYS = "biz_vip_expire_soon_days";
        /** 优惠券临期提醒提前天数 */
        String COUPON_EXPIRE_SOON_DAYS = "biz_coupon_expire_soon_days";
    }

    /**
     * 通知推送
     */
    interface Notify {
        /** 微信小程序通用订阅消息模板 ID（thing1/thing2） */
        String WX_MA_SUBSCRIBE_TEMPLATE_ID = "biz_wx_ma_subscribe_template_id";
    }

    /**
     * 在线客服（sys_config）
     * type：1电话 2客服微信码 3企业微信码
     */
    interface CustomerService {
        String TYPE = "biz_customer_service_type";
        String PHONE = "biz_customer_service_phone";
        String WX_QRCODE = "biz_customer_service_wx_qrcode";
        String WECOM_QRCODE = "biz_customer_service_wecom_qrcode";
    }

    /**
     * 会员品牌图（OSS URL，存于 sys_config）
     */
    interface VipAsset {
        String BRAND_ICON = "biz_vip_brand_icon";
        String BADGE_ICON = "biz_vip_badge_icon";
        String CARD_BG = "biz_vip_card_bg";
    }

    /**
     * 邀请好友海报主图（OSS URL，存于 sys_config）
     */
    interface InviteAsset {
        String FRIENDS_COVER = "invite_friends_cover";
    }
}
