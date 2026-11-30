package com.sqx.app.consulting.coupon.domain.entity;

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
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券模板（coupon_template）
 */
@Getter
@Setter
@TableName("coupon_template")
@Schema(name = "CouponTemplate", description = "优惠券模板")
public class CouponTemplate implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "券模板ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "优惠券名称")
    @TableField("name")
    private String name;

    @Schema(description = "面额")
    @TableField("amount")
    private BigDecimal amount;

    @Schema(description = "使用门槛")
    @TableField("threshold")
    private BigDecimal threshold;

    @Schema(description = "适用咨询类型：0全部 1图文 2电话")
    @TableField("consult_type")
    private Integer consultType;

    @Schema(description = "是否用户会员专属：0否 1是")
    @TableField("vip_only")
    private Integer vipOnly;

    @Schema(description = "说明")
    @TableField("description")
    private String description;

    @Schema(description = "使用规则")
    @TableField("use_rule")
    private String useRule;

    @Schema(description = "可领取/生效开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("start_time")
    private LocalDateTime startTime;

    @Schema(description = "可领取/生效结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("end_time")
    private LocalDateTime endTime;

    @Schema(description = "总库存")
    @TableField("total_stock")
    private Integer totalStock;

    @Schema(description = "已发放数量")
    @TableField("received_count")
    private Integer receivedCount;

    @Schema(description = "每人限领数量")
    @TableField("per_user_limit")
    private Integer perUserLimit;

    @Schema(description = "状态：0停用 1启用")
    @TableField("status")
    private Integer status;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
