package com.sqx.app.consulting.report.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 提交举报出参
 */
@Data
public class ReportSaveVo {

    @Schema(description = "举报单号")
    private String reportNo;
}
