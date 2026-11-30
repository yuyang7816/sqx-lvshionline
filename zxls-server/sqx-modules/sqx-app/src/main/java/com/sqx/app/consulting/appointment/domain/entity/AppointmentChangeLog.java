package com.sqx.app.consulting.appointment.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 预约改期日志
 */
@Getter
@Setter
@TableName("appointment_change_log")
@Schema(name = "AppointmentChangeLog", description = "预约改期日志")
public class AppointmentChangeLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "订单ID")
    @TableField("order_id")
    private Long orderId;

    @Schema(description = "律师ID")
    @TableField("practitioner_id")
    private Long practitionerId;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "原预约时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("old_appoint_time")
    private LocalDateTime oldAppointTime;

    @Schema(description = "新预约时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("new_appoint_time")
    private LocalDateTime newAppointTime;

    @Schema(description = "操作人类型 practitioner/admin")
    @TableField("operator_type")
    private String operatorType;

    @Schema(description = "操作人用户ID")
    @TableField("operator_user_id")
    private Long operatorUserId;

    @Schema(description = "备注")
    @TableField("remark")
    private String remark;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
