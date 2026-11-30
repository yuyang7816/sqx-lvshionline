package com.sqx.app.consulting.appointment.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 可预约时段查询入参（§4.8.1）
 */
@Data
public class ScheduleAvailableBo {

    @NotNull(message = "律师ID不能为空")
    @Schema(description = "律师ID")
    private Long practitionerId;

    @Schema(description = "咨询类型 1图文 2电话")
    private Integer consultType;

    @Schema(description = "指定日期列表 yyyy-MM-dd")
    private List<String> dates;

    @Schema(description = "起始日期 yyyy-MM-dd")
    private String startDate;

    @Schema(description = "结束日期 yyyy-MM-dd")
    private String endDate;

    @Schema(description = "查询天数（与 startDate 配合，如今明=2）")
    private Integer days;
}
