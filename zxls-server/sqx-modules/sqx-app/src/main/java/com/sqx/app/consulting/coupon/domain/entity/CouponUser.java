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
 * 用户优惠券（coupon_user）
 */
@Getter
@Setter
@TableName("coupon_user")
@Schema(name = "CouponUser", description = "用户优惠券")
public class CouponUser implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户券ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "券模板ID")
    @TableField("template_id")
    private Long templateId;

    @Schema(description = "优惠券名称")
    @TableField("name")
    private String name;

    @Schema(description = "状态 couponStatus：0未使用 1已使用 2已过期")
    @TableField("status")
    private Integer status;

    @Schema(description = "锁定订单ID（待付款占用）")
    @TableField("locked_order_id")
    private Long lockedOrderId;

    @Schema(description = "面额")
    @TableField("amount")
    private BigDecimal amount;

    @Schema(description = "使用门槛")
    @TableField("threshold")
    private BigDecimal threshold;

    @Schema(description = "说明")
    @TableField("description")
    private String description;

    @Schema(description = "使用规则")
    @TableField("use_rule")
    private String useRule;

    @Schema(description = "适用咨询类型：0全部 1图文 2电话")
    @TableField("consult_type")
    private Integer consultType;

    @Schema(description = "是否用户会员专属（发放快照）：0否 1是")
    @TableField("vip_only")
    private Integer vipOnly;

    @Schema(description = "生效开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("start_time")
    private LocalDateTime startTime;

    @Schema(description = "过期时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("expire_time")
    private LocalDateTime expireTime;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
