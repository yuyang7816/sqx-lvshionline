package com.sqx.app.consulting.practitioner.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 入驻提交出参
 */
@Data
public class PractitionerApplyVo {

    @Schema(description = "律师ID")
    private Long practitionerId;

    @Schema(description = "审核状态")
    private Integer auditStatus;
}
