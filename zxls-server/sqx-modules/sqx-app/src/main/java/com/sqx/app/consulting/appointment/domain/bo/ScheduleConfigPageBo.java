package com.sqx.app.consulting.appointment.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 排班配置分页（§6 管理端）
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ScheduleConfigPageBo extends PageParam {

    @Schema(description = "关键词：律师姓名/手机号")
    private String keyword;
}
