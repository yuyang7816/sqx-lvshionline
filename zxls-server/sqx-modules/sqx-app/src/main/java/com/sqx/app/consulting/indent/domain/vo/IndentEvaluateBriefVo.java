package com.sqx.app.consulting.indent.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 订单详情内评价摘要（兼容 msgInfo.evaluate 字段）
 */
@Data
public class IndentEvaluateBriefVo {

    @Schema(description = "星级（前端 satisfactionFlag）")
    private Integer satisfactionFlag;

    @Schema(description = "评价标签，逗号分隔（前端 evaluateTags）")
    private String evaluateTags;

    @Schema(description = "评价内容（前端 evaluateMessage）")
    private String evaluateMessage;

    @Schema(description = "星级")
    private Integer star;

    @Schema(description = "评价标签")
    private String tags;

    @Schema(description = "评价内容")
    private String content;
}
