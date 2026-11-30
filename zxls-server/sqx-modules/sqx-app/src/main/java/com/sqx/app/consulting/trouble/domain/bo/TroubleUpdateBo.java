package com.sqx.app.consulting.trouble.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 更新法律分类（§6 管理端）
 */
@Data
public class TroubleUpdateBo {

    @NotNull(message = "法律分类ID不能为空")
    @Schema(description = "法律分类ID")
    private Long id;

    @NotBlank(message = "法律分类名称不能为空")
    @Schema(description = "名称")
    private String name;

    @Schema(description = "父级法律分类ID，0=一级")
    private Long parentId;

    @Schema(description = "图标地址")
    private String icon;

    @Schema(description = "分类页头图URL")
    private String bannerImage;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "描述")
    private String description;
}
