package com.sqx.app.base.region.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 城市列表项
 */
@Data
public class CityVo {

    @Schema(description = "城市编码")
    private String cityCode;

    @Schema(description = "城市名称")
    private String cityName;

    @Schema(description = "是否热门")
    private Boolean hot;
}
