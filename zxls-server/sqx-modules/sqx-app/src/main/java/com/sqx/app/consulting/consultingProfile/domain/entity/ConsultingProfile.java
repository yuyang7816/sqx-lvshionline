package com.sqx.app.consulting.consultingProfile.domain.entity;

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
 * 当事人档案（consulting_profile）
 */
@Getter
@Setter
@TableName("consulting_profile")
@Schema(name = "ConsultingProfile", description = "当事人档案")
public class ConsultingProfile implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "档案ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "所属用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "当事人姓名")
    @TableField("name")
    private String name;

    @Schema(description = "性别")
    @TableField("sex")
    private Integer sex;

    @Schema(description = "年龄")
    @TableField("age")
    private Integer age;

    @Schema(description = "联系电话")
    @TableField("phone")
    private String phone;

    @Schema(description = "与账号用户关系")
    @TableField("relation")
    private String relation;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
