package com.sqx.app.base.region.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class RegionCityPageBo extends PageParam {

    @Schema(description = "城市名称（模糊）")
    private String cityName;

    @Schema(description = "状态 0停用 1启用")
    private Integer status;
}
