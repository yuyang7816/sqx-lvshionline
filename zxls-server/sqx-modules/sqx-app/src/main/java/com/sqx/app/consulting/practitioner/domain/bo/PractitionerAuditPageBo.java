package com.sqx.app.consulting.practitioner.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理端律师入驻审核分页查询
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class PractitionerAuditPageBo extends PageParam {

    @Schema(description = "关键词（姓名/手机号）")
    private String keyword;

    @Schema(description = "入驻审核状态 auditStatus：1审核中 2已通过 3已拒绝")
    private Integer auditStatus;
}
