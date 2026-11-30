package com.sqx.app.consulting.report.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 律师提交申诉
 */
@Data
public class ReportAppealBo {

    @NotNull(message = "举报ID不能为空")
    @Schema(description = "举报ID")
    private Long id;

    @NotBlank(message = "申诉说明不能为空")
    @Schema(description = "申诉说明")
    private String content;

    @Schema(description = "申诉举证图片/视频地址列表")
    private List<String> imageUrls;
}
