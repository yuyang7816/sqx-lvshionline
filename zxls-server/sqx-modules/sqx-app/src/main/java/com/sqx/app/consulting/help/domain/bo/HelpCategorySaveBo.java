package com.sqx.app.consulting.help.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 新增帮助分类（§6 管理端）
 */
@Data
public class HelpCategorySaveBo {

    @NotBlank(message = "分类名称不能为空")
    @Schema(description = "分类名称")
    private String name;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态：0停用 1启用")
    private Integer status;
}
