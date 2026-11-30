package com.sqx.app.consulting.prescription.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端处方 VO（明文）
 */
@Data
public class PrescriptionAdminVo {

    @Schema(description = "处方ID")
    private Long id;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "律师ID")
    private Long practitionerId;

    @Schema(description = "律师姓名")
    private String practitionerName;

    @Schema(description = "患者姓名")
    private String patientName;

    @Schema(description = "诊断")
    private String diagnosis;

    @Schema(description = "药品 JSON")
    private String medicinesJson;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
