package com.sqx.app.consulting.evaluate.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 管理端评价可见性更新
 */
@Data
public class EvaluateAdminVisibleBo {

    @NotNull(message = "评价ID不能为空")
    @Schema(description = "评价ID")
    private Long id;

    @NotNull(message = "可见状态不能为空")
    @Schema(description = "是否展示：0隐藏 1展示")
    private Integer visible;
}
