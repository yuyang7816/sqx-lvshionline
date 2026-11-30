package com.sqx.app.vip.order.domain.entity;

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
 * 会员购买订单
 */
@Getter
@Setter
@TableName("vip_order")
@Schema(name = "VipOrder", description = "会员购买订单")
public class VipOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "会员订单ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "会员订单号")
    @TableField("order_no")
    private String orderNo;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "适用端：1用户端 2律师端")
    @TableField("target_role")
    private Integer targetRole;

    @Schema(description = "套餐ID")
    @TableField("plan_id")
    private Long planId;

    @Schema(description = "套餐名称快照")
    @TableField("plan_name")
    private String planName;

    @Schema(description = "购买月数")
    @TableField("month")
    private Integer month;

    @Schema(description = "支付金额")
    @TableField("amount")
    private BigDecimal amount;

    @Schema(description = "支付渠道 wallet/wx/ali")
    @TableField("pay_channel")
    private String payChannel;

    @Schema(description = "交易类型")
    @TableField("pay_trade_type")
    private String payTradeType;

    @Schema(description = "0待支付 1已支付 2已取消")
    @TableField("order_status")
    private Integer orderStatus;

    @Schema(description = "第三方支付流水号")
    @TableField("trade_no")
    private String tradeNo;

    @Schema(description = "支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("pay_time")
    private LocalDateTime payTime;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
