package com.sqx.app.consulting.evaluate.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 管理端评价详情
 */
@Data
public class EvaluateAdminInfoBo {

    @NotNull(message = "评价ID不能为空")
    @Schema(description = "评价ID")
    private Long id;
}
