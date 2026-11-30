package com.sqx.app.wallet.recharge.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class WalletRechargeVo {

    @Schema(description = "充值单号")
    private String orderNo;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "渠道拉起参数")
    private String payPayload;
}
