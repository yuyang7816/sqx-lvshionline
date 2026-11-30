package com.sqx.app.consulting.prescription.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理端处方分页
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class PrescriptionAdminPageBo extends PageParam {

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "律师ID")
    private Long practitionerId;

    @Schema(description = "关键词（诊断）")
    private String keyword;
}
