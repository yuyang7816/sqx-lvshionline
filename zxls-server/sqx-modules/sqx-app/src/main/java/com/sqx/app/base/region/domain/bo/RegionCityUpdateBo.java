package com.sqx.app.base.region.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class RegionCityUpdateBo {

    @NotNull(message = "ID不能为空")
    @Schema(description = "主键")
    private Long id;

    @NotBlank(message = "城市编码不能为空")
    @Schema(description = "城市编码")
    private String cityCode;

    @NotBlank(message = "城市名称不能为空")
    @Schema(description = "城市名称")
    private String cityName;

    @Schema(description = "是否热门 0否 1是")
    private Integer hot;

    @Schema(description = "排序")
    private Integer sortOrder;

    @NotNull(message = "状态不能为空")
    @Schema(description = "状态 0停用 1启用")
    private Integer status;
}
