package com.sqx.app.consulting.report.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 我的举报分页（§4.15.6）
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ReportMyPageBo extends PageParam {

    @Schema(description = "处理状态，可选")
    private Integer status;
}
