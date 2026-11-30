package com.sqx.app.base.region.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理端城市 VO
 */
@Data
public class RegionCityAdminVo {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "城市编码")
    private String cityCode;

    @Schema(description = "城市名称")
    private String cityName;

    @Schema(description = "是否热门 0否 1是")
    private Integer hot;

    @Schema(description = "排序")
    private Integer sortOrder;

    @Schema(description = "状态 0停用 1启用")
    private Integer status;
}
