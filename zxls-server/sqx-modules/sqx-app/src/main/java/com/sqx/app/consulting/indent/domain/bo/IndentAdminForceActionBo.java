package com.sqx.app.consulting.indent.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 管理端订单强制操作
 */
@Data
public class IndentAdminForceActionBo {

    @NotNull(message = "订单ID不能为空")
    @Schema(description = "订单ID")
    private Long id;

    @NotBlank(message = "操作类型不能为空")
    @Schema(description = "操作类型：cancel强制取消 finish强制结束")
    private String action;

    @NotBlank(message = "操作原因不能为空")
    @Schema(description = "操作备注/原因（审计必填）")
    private String remark;
}
