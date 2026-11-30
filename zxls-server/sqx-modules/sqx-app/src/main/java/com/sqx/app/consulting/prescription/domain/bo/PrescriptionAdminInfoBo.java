package com.sqx.app.consulting.prescription.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 管理端处方详情
 */
@Data
public class PrescriptionAdminInfoBo {

    @NotNull(message = "处方ID不能为空")
    @Schema(description = "处方ID")
    private Long id;
}
