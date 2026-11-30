package com.sqx.app.consulting.indent.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 管理端退款审核操作（§6 /admin/indent/refundAudit）
 */
@Data
public class IndentRefundAuditBo {

    @NotNull(message = "订单ID不能为空")
    @Schema(description = "订单ID")
    private Long id;

    @NotNull(message = "审核结果不能为空")
    @Schema(description = "是否同意退款")
    private Boolean pass;

    @Schema(description = "拒绝原因（拒绝时必填）")
    private String rejectReason;
}
