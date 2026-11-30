package com.sqx.app.consulting.report.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 举报详情（§6 管理端）
 */
@Data
public class ReportInfoBo {

    @NotNull(message = "举报ID不能为空")
    @Schema(description = "举报ID")
    private Long id;
}
