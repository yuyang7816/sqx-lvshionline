package com.sqx.app.consulting.feedback.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 管理端意见反馈处理
 */
@Data
public class FeedbackAdminHandleBo {

    @NotNull(message = "反馈ID不能为空")
    @Schema(description = "反馈ID")
    private Long id;

    @NotNull(message = "处理状态不能为空")
    @Schema(description = "处理状态：1已回复 2已关闭")
    private Integer status;

    @Schema(description = "运营回复")
    private String reply;
}
