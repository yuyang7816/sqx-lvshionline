package com.sqx.app.consulting.prescription.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 处方详情出参（§4.12.2，与 msgInfo 解析字段兼容）
 */
@Data
public class PrescriptionInfoVo {

    @Schema(description = "处方ID")
    private Long id;

    @Schema(description = "处方ID（prescriptionId 兼容）")
    private Long prescriptionId;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单ID（indentId 兼容）")
    private Long indentId;

    @Schema(description = "诊断")
    private String diagnosis;

    @Schema(description = "律师用户ID（msgInfo riderUserId 兼容）")
    private Long riderUserId;

    @Schema(description = "当事人姓名")
    private String visitorName;

    @Schema(description = "当事人年龄")
    private Integer visitorAge;

    @Schema(description = "药品列表")
    private List<PrescriptionMedicineVo> prescriptionMedicineList;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "开方时间")
    private LocalDateTime createTime;
}
