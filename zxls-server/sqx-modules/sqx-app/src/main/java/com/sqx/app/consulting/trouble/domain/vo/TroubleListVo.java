package com.sqx.app.consulting.trouble.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 法律分类列表项（§4.2.2）
 */
@Data
public class TroubleListVo {

    @Schema(description = "法律分类ID")
    private Long id;

    @Schema(description = "法律分类ID（兼容字段）")
    private Long troubleId;

    @Schema(description = "父级法律分类ID，0=一级")
    private Long parentId;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "图标地址")
    private String imageUrl;

    @Schema(description = "分类页头图URL")
    private String bannerImage;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "分类说明")
    private String description;
}
