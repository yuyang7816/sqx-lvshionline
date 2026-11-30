package com.sqx.app.consulting.practitioner.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 律师详情查询入参
 */
@Data
public class PractitionerInfoBo {

    @NotNull(message = "律师ID不能为空")
    @Schema(description = "律师ID（practitionerId）")
    private Long id;

    @Schema(description = "用户ID（兼容前端；关注态以 token 为准）")
    private Long userId;
}
