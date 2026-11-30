package com.sqx.app.vip.plan.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员套餐
 *
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-08-07 16:51:13
 */
@Getter
@Setter
@TableName("vip_plan")
@Schema(name = "VipPlan", description = "会员套餐	")
public class VipPlan implements Serializable {

    private static final long serialVersionUID = 1L;
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "会员名称")
    @TableField("name")
    private String name;

    @Schema(description = "月数")
    @TableField("month")
    private Integer month;

    @Schema(description = "权益天数（有值则优先于月数）")
    @TableField("days")
    private Integer days;

    @Schema(description = "会员价格")
    @TableField("amount")
    private BigDecimal amount;

    @Schema(description = "原价")
    @TableField("original_amount")
    private BigDecimal originalAmount;

    @Schema(description = "套餐角标/描述")
    @TableField("description")
    private String description;

    @Schema(description = "图文咨询会员折扣率(0~1，如0.88=8.8折)")
    @TableField("graphic_discount_rate")
    private BigDecimal graphicDiscountRate;

    @Schema(description = "电话咨询会员折扣率(0~1，如0.88=8.8折)")
    @TableField("phone_discount_rate")
    private BigDecimal phoneDiscountRate;

    @Schema(description = "排序")
    @TableField("sort")
    private Integer sort;

    @Schema(description = "适用端：1用户端 2律师端")
    @TableField("target_role")
    private Integer targetRole;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;

}
