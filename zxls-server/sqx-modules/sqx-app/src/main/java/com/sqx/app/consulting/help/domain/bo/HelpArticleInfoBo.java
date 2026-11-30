package com.sqx.app.consulting.help.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 帮助文章详情/删除（§6 管理端）
 */
@Data
public class HelpArticleInfoBo {

    @NotNull(message = "文章ID不能为空")
    @Schema(description = "帮助文章ID")
    private Long id;
}
