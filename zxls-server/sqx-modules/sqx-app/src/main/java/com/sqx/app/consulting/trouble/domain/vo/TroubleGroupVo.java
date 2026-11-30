package com.sqx.app.consulting.trouble.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 困扰分组（筛选面板：一级标题 + 二级标签）
 */
@Data
public class TroubleGroupVo {

    @Schema(description = "一级法律分类ID")
    private Long id;

    @Schema(description = "一级法律分类ID（兼容）")
    private Long troubleId;

    @Schema(description = "分组标题（一级名称）")
    private String troubleTypeName;

    @Schema(description = "一级名称")
    private String name;

    @Schema(description = "图标")
    private String imageUrl;

    @Schema(description = "二级标签列表")
    private List<TroubleListVo> troubles = new ArrayList<>();
}
