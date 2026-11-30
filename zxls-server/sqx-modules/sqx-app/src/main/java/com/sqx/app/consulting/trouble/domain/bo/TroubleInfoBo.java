package com.sqx.app.consulting.trouble.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 法律分类详情/删除（§6 管理端）
 */
@Data
public class TroubleInfoBo {

    @NotNull(message = "法律分类ID不能为空")
    @Schema(description = "法律分类ID")
    private Long id;
}
