package com.sqx.app.consulting.help.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 帮助分类分页查询（§6 管理端）
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class HelpCategoryPageBo extends PageParam {

    @Schema(description = "分类名称（模糊）")
    private String name;

    @Schema(description = "状态：0停用 1启用")
    private Integer status;
}
