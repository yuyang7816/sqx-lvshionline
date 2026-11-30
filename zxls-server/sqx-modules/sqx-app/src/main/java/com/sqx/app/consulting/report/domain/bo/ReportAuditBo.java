package com.sqx.app.consulting.report.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 举报审核（§6 管理端）
 */
@Data
public class ReportAuditBo {

    @NotNull(message = "举报ID不能为空")
    @Schema(description = "举报ID")
    private Long id;

    @NotNull(message = "处理状态不能为空")
    @Schema(description = "处理状态：1已处理 2驳回")
    private Integer status;

    @Schema(description = "处理备注")
    private String handleRemark;

    @Schema(description = "是否禁用被举报用户")
    private Boolean banUser;

    @Schema(description = "是否下架被举报律师")
    private Boolean unshelfPractitioner;
}
