package com.sqx.app.consulting.prescription.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 保存处方入参（§4.12.1）
 */
@Data
public class PrescriptionSaveBo {

    @Schema(description = "订单ID（orderId）")
    private Long orderId;

    @Schema(description = "诊断")
    private String diagnosis;

    @Schema(description = "药品列表，至少 1 条")
    private List<PrescriptionMedicineBo> medicines;
}
