package com.sqx.app.consulting.report.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 提交举报（§4.15.5）
 */
@Data
public class ReportSaveBo {

    @Schema(description = "举报目标类型：practitioner/user/indent")
    private String targetType;

    @Schema(description = "举报目标业务ID")
    private Long targetId;

    @Schema(description = "举报原因编码")
    private String reasonCode;

    @Schema(description = "举报原因说明")
    private String reasonText;

    @Schema(description = "举报详细内容")
    private String content;

    @Schema(description = "举证图片地址列表")
    private List<String> imageUrls;

    @Schema(description = "举证视频地址列表")
    private List<String> videoUrls;
}
