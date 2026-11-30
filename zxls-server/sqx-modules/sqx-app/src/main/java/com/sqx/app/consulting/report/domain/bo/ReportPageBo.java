package com.sqx.app.consulting.report.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 举报分页查询（§6 管理端）
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ReportPageBo extends PageParam {

    @Schema(description = "举报单号（模糊）")
    private String reportNo;

    @Schema(description = "举报目标类型：practitioner/user/indent")
    private String targetType;

    @Schema(description = "处理状态：0待处理 1已处理 2驳回")
    private Integer status;

    @Schema(description = "申诉状态：0未申诉 1申诉中 2申诉通过 3申诉驳回")
    private Integer appealStatus;

    @Schema(description = "是否隐藏：0否 1是")
    private Integer hidden;
}
