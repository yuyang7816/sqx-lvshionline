package com.sqx.app.consulting.prescription.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 处方药品出参（与 msgInfo prescriptionMedicineList 兼容）
 */
@Data
public class PrescriptionMedicineVo {

    @Schema(description = "药品名称")
    private String drugName;

    @Schema(description = "药品名称（msgInfo name 兼容）")
    private String name;

    @Schema(description = "规格")
    private String spec;

    @Schema(description = "给药方式")
    private String usageAdmin;

    @Schema(description = "用法用量")
    private String dosage;
}
