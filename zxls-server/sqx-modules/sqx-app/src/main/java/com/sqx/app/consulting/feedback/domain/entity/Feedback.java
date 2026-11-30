package com.sqx.app.consulting.feedback.domain.entity;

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
 * 意见反馈
 */
@Getter
@Setter
@TableName("feedback")
@Schema(name = "Feedback", description = "意见反馈")
public class Feedback implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "标题/联系方式（前端兼容字段）")
    @TableField("title")
    private String title;

    @Schema(description = "反馈内容")
    @TableField("content")
    private String content;

    @Schema(description = "联系方式")
    @TableField("contact")
    private String contact;

    @Schema(description = "反馈类型")
    @TableField("type")
    private Integer type;

    @Schema(description = "图片地址，逗号分隔")
    @TableField("images")
    private String images;

    @Schema(description = "处理状态：0待处理 1已回复 2已关闭")
    @TableField("status")
    private Integer status;

    @Schema(description = "运营回复")
    @TableField("reply")
    private String reply;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "处理时间")
    @TableField("handle_time")
    private LocalDateTime handleTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
