package com.sqx.app.consulting.feedback.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 提交意见反馈（§4.15.9）
 */
@Data
public class FeedbackSaveBo {

    @Schema(description = "反馈内容")
    private String content;

    @Schema(description = "联系方式")
    private String contact;

    @Schema(description = "标题（前端将联系方式写入 title，兼容）")
    private String title;

    @Schema(description = "反馈类型")
    private Integer type;

    @Schema(description = "图片地址列表")
    private List<String> imageUrls;
}
