package com.sqx.app.wallet.recharge.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class WalletRechargeBo {

    @Schema(description = "充值金额（元）")
    private BigDecimal amount;

    @Schema(description = "支付渠道 wx/ali")
    private String channel;

    @Schema(description = "交易类型 JSAPI/H5/APP/NATIVE")
    private String tradeType;

    @Schema(description = "微信场景：ma小程序 / oa公众号 / app / h5")
    private String wxScene;

    @Schema(description = "微信 openId（JSAPI 必填）")
    private String openId;

    @Schema(description = "支付成功回跳")
    private String redirectUri;
}
