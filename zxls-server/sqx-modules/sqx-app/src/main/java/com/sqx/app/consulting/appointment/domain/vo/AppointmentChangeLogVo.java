package com.sqx.app.consulting.appointment.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 预约改期日志
 */
@Data
public class AppointmentChangeLogVo {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "律师ID")
    private Long practitionerId;

    @Schema(description = "律师姓名")
    private String practitionerName;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户昵称")
    private String userName;

    @Schema(description = "用户手机号")
    private String userPhone;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "原预约时间")
    private LocalDateTime oldAppointTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "新预约时间")
    private LocalDateTime newAppointTime;

    @Schema(description = "操作人类型 practitioner/admin")
    private String operatorType;

    @Schema(description = "操作人用户ID")
    private Long operatorUserId;

    @Schema(description = "备注")
    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
