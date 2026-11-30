package com.sqx.app.consulting.practitioner.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 管理端律师入驻审核操作
 */
@Data
public class PractitionerAuditBo {

    @NotNull(message = "律师ID不能为空")
    @Schema(description = "律师ID")
    private Long id;

    @NotNull(message = "审核结果不能为空")
    @Schema(description = "是否通过")
    private Boolean pass;

    @Schema(description = "拒绝原因（拒绝时必填）")
    private String rejectReason;
}
