package com.sqx.app.consulting.professionalTitle.domain.entity;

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
 * 职称（professional_title）
 */
@Getter
@Setter
@TableName("professional_title")
@Schema(name = "ProfessionalTitle", description = "职称")
public class ProfessionalTitle implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "职称ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "职称类型ID")
    @TableField("type_id")
    private Long typeId;

    @Schema(description = "职称名称")
    @TableField("name")
    private String name;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
