package com.sqx.app.referral.withdraw.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-06-20 14:02:39
 */
@Data
public class WithdrawalAccountUpdateBo {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "用户id")
    private Long userId;

    @Schema(description = "账户名称")
    private String accountName;

    @Schema(description = "账户账号（支付宝账号；微信为收款码图片 URL）")
    private String accountNumber;

    @Schema(description = "账户类型 1微信 2支付宝")
    private Integer type;
}
