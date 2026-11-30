package com.sqx.app.consulting.prescription.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 处方药品条目（§4.12.1 medicines[]）
 */
@Data
public class PrescriptionMedicineBo {

    @Schema(description = "药品名称")
    private String drugName;

    @Schema(description = "规格（可选）")
    private String spec;

    @Schema(description = "给药方式，如口服给药")
    private String usageAdmin;

    @Schema(description = "用法用量")
    private String dosage;
}
