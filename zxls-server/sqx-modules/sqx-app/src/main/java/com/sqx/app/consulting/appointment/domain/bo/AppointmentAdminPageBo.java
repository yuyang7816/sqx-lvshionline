package com.sqx.app.consulting.appointment.domain.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 管理端预约总览分页
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AppointmentAdminPageBo extends PageParam {

    @Schema(description = "律师ID")
    private Long practitionerId;

    @Schema(description = "订单状态 orderStatus")
    private Integer orderStatus;

    @Schema(description = "关键词：律师姓名/手机号/订单号")
    private String keyword;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "预约开始时间")
    private LocalDateTime appointTimeStart;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "预约结束时间")
    private LocalDateTime appointTimeEnd;
}
