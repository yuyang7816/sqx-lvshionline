package com.sqx.app.consulting.practitioner.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 我的入驻状态 VO
 */
@Data
public class PractitionerMyStatusVo {

    @Schema(description = "律师ID")
    private Long practitionerId;

    @Schema(description = "审核状态 0未申请 1审核中 2已通过 3已拒绝")
    private Integer auditStatus;

    @Schema(description = "拒绝原因")
    private String rejectReason;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "职称")
    private String professionalTitle;

    @Schema(description = "是否平台认证")
    private Boolean certified;
}
