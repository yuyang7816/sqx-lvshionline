package com.sqx.app.consulting.practitioner.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 管理端律师详情查询
 */
@Data
public class PractitionerAuditInfoBo {

    @NotNull(message = "律师ID不能为空")
    @Schema(description = "律师ID")
    private Long id;
}
