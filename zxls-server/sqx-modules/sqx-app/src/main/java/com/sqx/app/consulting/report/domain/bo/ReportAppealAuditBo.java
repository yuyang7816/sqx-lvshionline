package com.sqx.app.consulting.report.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 管理端申诉审核
 */
@Data
public class ReportAppealAuditBo {

    @NotNull(message = "举报ID不能为空")
    @Schema(description = "举报ID")
    private Long id;

    @NotNull(message = "申诉处理状态不能为空")
    @Schema(description = "申诉状态：2申诉通过 3申诉驳回")
    private Integer appealStatus;

    @Schema(description = "处理备注")
    private String handleRemark;
}
