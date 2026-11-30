package com.sqx.app.consulting.help.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 帮助文章详情（§4.15.8）
 */
@Data
public class HelpArticleInfoVo {

    @Schema(description = "帮助文章ID")
    private Long helpWordId;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "正文富文本")
    private String content;
}
