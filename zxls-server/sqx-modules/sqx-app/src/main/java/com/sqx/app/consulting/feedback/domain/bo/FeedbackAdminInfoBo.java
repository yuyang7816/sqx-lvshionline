package com.sqx.app.consulting.feedback.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 管理端意见反馈详情
 */
@Data
public class FeedbackAdminInfoBo {

    @NotNull(message = "反馈ID不能为空")
    @Schema(description = "反馈ID")
    private Long id;
}
