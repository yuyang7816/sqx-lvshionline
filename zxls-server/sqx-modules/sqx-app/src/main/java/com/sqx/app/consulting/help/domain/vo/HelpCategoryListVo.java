package com.sqx.app.consulting.help.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 帮助分类列表项（§4.15.7）
 */
@Data
public class HelpCategoryListVo {

    @Schema(description = "分类ID")
    private Long id;

    @Schema(description = "分类名称")
    private String name;

    @Schema(description = "前端折叠状态（默认展开）")
    private Integer parentId;

    @Schema(description = "分类下问题列表")
    private List<HelpArticleListItemVo> articleList = new ArrayList<>();
}
