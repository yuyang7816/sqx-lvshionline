package com.sqx.app.wallet.wallet.domain.bo;

import com.sqx.app.wallet.wallet.enums.Operator;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 管理员调整钱包余额
 */
@Data
public class UserWalletUpdateAmountBo {

    @NotNull(message = "用户ID不能为空")
    @Schema(description = "用户ID")
    private Long userId;

    @NotBlank(message = "操作类型不能为空")
    @Schema(description = "操作 增加=incr，减少=decr", implementation = Operator.class)
    private String operator;

    @NotNull(message = "金额不能为空")
    @DecimalMin(value = "0.01", message = "金额必须大于0")
    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "账户类型：1消费零钱(默认) 2律师收益")
    private Integer accountType;

    @Schema(description = "流水标题，默认「管理员调账」")
    private String title;

    @NotBlank(message = "调账原因不能为空")
    @Schema(description = "调账原因（写入流水明细）")
    private String remark;
}
