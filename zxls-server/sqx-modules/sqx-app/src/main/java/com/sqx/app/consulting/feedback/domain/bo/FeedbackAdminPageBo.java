package com.sqx.app.consulting.feedback.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理端意见反馈分页
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class FeedbackAdminPageBo extends PageParam {

    @Schema(description = "关键词（内容/联系方式）")
    private String keyword;

    @Schema(description = "处理状态：0待处理 1已回复 2已关闭")
    private Integer status;

    @Schema(description = "反馈类型")
    private Integer type;
}
