package com.sqx.app.base.region.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 城市（region_city）
 */
@Getter
@Setter
@TableName("region_city")
@Schema(name = "RegionCity", description = "城市")
public class RegionCity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "城市编码")
    @TableField("city_code")
    private String cityCode;

    @Schema(description = "城市名称")
    @TableField("city_name")
    private String cityName;

    @Schema(description = "是否热门 0否 1是")
    @TableField("hot")
    private Integer hot;

    @Schema(description = "排序")
    @TableField("sort_order")
    private Integer sortOrder;

    @Schema(description = "状态 0停用 1启用")
    @TableField("status")
    private Integer status;
}
