package com.sqx.app.consulting.help.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 帮助文章分页查询（§6 管理端）
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class HelpArticlePageBo extends PageParam {

    @Schema(description = "文章标题（模糊）")
    private String title;

    @Schema(description = "分类名称（模糊，关联查询）")
    private String categoryName;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "状态：0停用 1启用")
    private Integer status;
}
