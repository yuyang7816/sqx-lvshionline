package com.sqx.app.consulting.prescription.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 保存处方出参（§4.12.1）
 */
@Data
public class PrescriptionSaveVo {

    @Schema(description = "处方ID")
    private Long prescriptionId;
}
