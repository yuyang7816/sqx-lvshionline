package com.sqx.app.base.banner.domain.bo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author sqx
 * @since 2025-05-16 13:49:04
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BannerPageBo extends PageParam {

    @Schema(description = "名称")
    private String name;

    @Schema(description = "分类：1首页轮播 2金刚区入口 3律师端工作台")
    private Integer classify;

    @Schema(description = "排除分类（如首页轮播列表排除律师工作台）")
    private Integer excludeClassify;

    @Schema(description = "状态1正常 2隐藏")
    private Integer state;
}
