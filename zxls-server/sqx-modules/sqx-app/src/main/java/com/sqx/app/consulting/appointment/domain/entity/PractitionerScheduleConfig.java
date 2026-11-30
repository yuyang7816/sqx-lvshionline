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
import java.time.LocalTime;

/**
 * 律师排班配置（practitioner_schedule_config）
 */
@Getter
@Setter
@TableName("practitioner_schedule_config")
@Schema(name = "PractitionerScheduleConfig", description = "律师排班配置")
public class PractitionerScheduleConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "配置ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "律师ID")
    @TableField("practitioner_id")
    private Long practitionerId;

    @Schema(description = "工作开始时间")
    @JsonFormat(pattern = "HH:mm")
    @TableField("work_start")
    private LocalTime workStart;

    @Schema(description = "工作结束时间")
    @JsonFormat(pattern = "HH:mm")
    @TableField("work_end")
    private LocalTime workEnd;

    @Schema(description = "时段粒度（分钟）")
    @TableField("slot_minutes")
    private Integer slotMinutes;

    @Schema(description = "休息/关闭时段 JSON")
    @TableField("rest_slots_json")
    private String restSlotsJson;

    @Schema(description = "1启用自定义 0使用系统默认")
    @TableField("status")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
