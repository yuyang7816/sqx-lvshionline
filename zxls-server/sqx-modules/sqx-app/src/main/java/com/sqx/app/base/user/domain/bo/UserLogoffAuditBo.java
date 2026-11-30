package com.sqx.app.base.user.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class UserLogoffAuditBo {

    @NotNull(message = "ID不能为空")
    @Schema(description = "工单ID")
    private Long id;

    @NotNull(message = "审核结果不能为空")
    @Schema(description = "1通过 2驳回")
    private Integer status;

    @Schema(description = "审核备注")
    private String auditRemark;
}
