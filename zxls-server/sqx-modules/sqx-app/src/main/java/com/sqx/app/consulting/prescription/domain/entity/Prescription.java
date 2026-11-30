package com.sqx.app.consulting.prescription.domain.entity;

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
 * 处方（prescription）
 */
@Getter
@Setter
@TableName("prescription")
@Schema(name = "Prescription", description = "处方")
public class Prescription implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "处方ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "关联订单ID")
    @TableField("order_id")
    private Long orderId;

    @Schema(description = "开方律师ID")
    @TableField("practitioner_id")
    private Long practitionerId;

    @Schema(description = "诊断")
    @TableField("diagnosis")
    private String diagnosis;

    @Schema(description = "药品 JSON")
    @TableField("medicines_json")
    private String medicinesJson;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
