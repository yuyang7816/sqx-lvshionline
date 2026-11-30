package com.sqx.app.consulting.help.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 更新帮助文章（§6 管理端）
 */
@Data
public class HelpArticleUpdateBo {

    @NotNull(message = "文章ID不能为空")
    @Schema(description = "帮助文章ID")
    private Long id;

    @NotNull(message = "分类ID不能为空")
    @Schema(description = "分类ID")
    private Long categoryId;

    @NotBlank(message = "文章标题不能为空")
    @Schema(description = "标题")
    private String title;

    @Schema(description = "正文富文本")
    private String content;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态：0停用 1启用")
    private Integer status;
}
