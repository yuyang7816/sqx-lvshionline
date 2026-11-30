package com.sqx.app.consulting.help.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 帮助分类详情/删除（§6 管理端）
 */
@Data
public class HelpCategoryInfoBo {

    @NotNull(message = "分类ID不能为空")
    @Schema(description = "分类ID")
    private Long id;
}
