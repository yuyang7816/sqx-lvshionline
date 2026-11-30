package com.sqx.app.vip.order.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 创建会员订单并支付入参（§4.13.3）
 */
@Data
public class VipOrderCreateAndPayBo {

    @Schema(description = "套餐ID")
    private Long planId;

    @Schema(description = "支付渠道：wallet/wx/ali")
    private String channel;

    @Schema(description = "微信 openId（JSAPI 必填）")
    private String openId;

    @Schema(description = "交易类型 JSAPI/H5/APP/NATIVE，默认 JSAPI")
    private String tradeType;

    @Schema(description = "微信场景：ma小程序 / oa公众号 / app / h5")
    private String wxScene;

    @Schema(description = "支付成功后重定向 URI")
    private String redirectUri;
}
