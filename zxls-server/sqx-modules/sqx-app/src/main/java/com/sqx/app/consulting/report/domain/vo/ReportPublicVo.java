package com.sqx.app.consulting.report.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户端投诉公示项（不含举证与举报人信息）
 */
@Data
public class ReportPublicVo {

    @Schema(description = "举报ID")
    private Long id;

    @Schema(description = "投诉原因")
    private String reasonText;

    @Schema(description = "处理状态：0待处理 1已处理 2驳回")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "投诉时间")
    private LocalDateTime createTime;
}
