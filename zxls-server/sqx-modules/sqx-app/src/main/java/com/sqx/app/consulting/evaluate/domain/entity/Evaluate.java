package com.sqx.app.consulting.evaluate.domain.entity;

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
 * 咨询评价（evaluate）
 */
@Getter
@Setter
@TableName("evaluate")
@Schema(name = "Evaluate", description = "咨询评价")
public class Evaluate implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "评价ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "订单ID")
    @TableField("order_id")
    private Long orderId;

    @Schema(description = "评价用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "律师ID")
    @TableField("practitioner_id")
    private Long practitionerId;

    @Schema(description = "评分 1-5")
    @TableField("star")
    private Integer star;

    @Schema(description = "评价标签")
    @TableField("tags")
    private String tags;

    @Schema(description = "评价内容")
    @TableField("content")
    private String content;

    @Schema(description = "咨询类型 1图文 2电话")
    @TableField("consult_type")
    private Integer consultType;

    @Schema(description = "是否展示：0隐藏 1展示")
    @TableField("visible")
    private Integer visible;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
