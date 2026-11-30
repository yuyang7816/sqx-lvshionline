package com.sqx.app.consulting.report.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * 律师详情-投诉公示分页
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ReportPublicPageBo extends PageParam {

    @NotNull(message = "律师ID不能为空")
    @Schema(description = "律师ID")
    private Long practitionerId;
}
