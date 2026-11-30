package com.sqx.app.consulting.help.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 帮助分类下文章摘要
 */
@Data
public class HelpArticleListItemVo {

    @Schema(description = "帮助文章ID（helpWordId）")
    private Long helpWordId;

    @Schema(description = "标题")
    private String title;
}
