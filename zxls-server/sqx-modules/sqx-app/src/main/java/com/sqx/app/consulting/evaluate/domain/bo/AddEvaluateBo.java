package com.sqx.app.consulting.evaluate.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 提交评价（§4.5.2，兼容前端 evaluate.vue 字段名）
 */
@Data
public class AddEvaluateBo {

    @Schema(description = "订单ID（文档 indentId/orderId）")
    private Long indentId;

    @Schema(description = "订单ID（别名）")
    private Long orderId;

    @Schema(description = "订单号/ID（前端 indentNumber）")
    private String indentNumber;

    @Schema(description = "满意度 1-5（前端 satisfactionFlag）")
    private Integer satisfactionFlag;

    @Schema(description = "评分 1-5")
    private Integer star;

    @Schema(description = "评价标签（前端 evaluateTags，逗号分隔）")
    private String evaluateTags;

    @Schema(description = "评价标签（文档 tags）")
    private String tags;

    @Schema(description = "标签编码")
    private String tagCodes;

    @Schema(description = "评价内容（前端 evaluateMessage）")
    private String evaluateMessage;

    @Schema(description = "评价内容")
    private String content;
}
