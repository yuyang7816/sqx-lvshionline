package com.sqx.app.consulting.indent.domain.entity;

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
 * 咨询订单（indent）
 */
@Getter
@Setter
@TableName("indent")
@Schema(name = "Indent", description = "咨询订单")
public class Indent implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "订单ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "订单号")
    @TableField("order_no")
    private String orderNo;

    @Schema(description = "客户端幂等键")
    @TableField("client_request_id")
    private String clientRequestId;

    @Schema(description = "下单用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "律师ID")
    @TableField("practitioner_id")
    private Long practitionerId;

    @Schema(description = "咨询类型 consultType：1图文 2电话")
    @TableField("consult_type")
    private Integer consultType;

    @Schema(description = "当事人档案ID")
    @TableField("profile_id")
    private Long profileId;

    @Schema(description = "问题描述")
    @TableField("description")
    private String description;

    @Schema(description = "图片 JSON 数组")
    @TableField("images_json")
    private String imagesJson;

    @Schema(description = "预约时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("appoint_time")
    private LocalDateTime appointTime;

    @Schema(description = "原价")
    @TableField("original_amount")
    private BigDecimal originalAmount;

    @Schema(description = "实付金额")
    @TableField("pay_amount")
    private BigDecimal payAmount;

    @Schema(description = "支付渠道 wallet/wx/ali")
    @TableField("pay_channel")
    private String payChannel;

    @Schema(description = "交易类型")
    @TableField("pay_trade_type")
    private String payTradeType;

    @Schema(description = "渠道交易号")
    @TableField("pay_trade_no")
    private String payTradeNo;

    @Schema(description = "支付成功时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("pay_time")
    private LocalDateTime payTime;

    @Schema(description = "会员折扣金额")
    @TableField("vip_discount_amount")
    private BigDecimal vipDiscountAmount;

    @Schema(description = "优惠券抵扣金额")
    @TableField("coupon_amount")
    private BigDecimal couponAmount;

    @Schema(description = "优惠券ID")
    @TableField("coupon_id")
    private Long couponId;

    @Schema(description = "订单状态 orderStatus")
    @TableField("order_status")
    private Integer orderStatus;

    @Schema(description = "支付截止时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("expire_time")
    private LocalDateTime expireTime;

    @Schema(description = "会话ID")
    @TableField("session_id")
    private Long sessionId;

    @Schema(description = "用户退款申请原因")
    @TableField("refund_reason")
    private String refundReason;

    @Schema(description = "管理端拒绝退款原因")
    @TableField("refund_reject_reason")
    private String refundRejectReason;

    @Schema(description = "进入退款中前的订单状态")
    @TableField("refund_from_status")
    private Integer refundFromStatus;

    @Schema(description = "商户退款单号")
    @TableField("refund_no")
    private String refundNo;

    @Schema(description = "渠道退款单号")
    @TableField("refund_trade_no")
    private String refundTradeNo;

    @Schema(description = "退款成功时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("refund_time")
    private LocalDateTime refundTime;

    @Schema(description = "结算状态：0未结算 1已结算")
    @TableField("settlement_status")
    private Integer settlementStatus;

    @Schema(description = "平台抽成金额(实付×平台比例，下单预写/结算核对)")
    @TableField("platform_commission")
    private BigDecimal platformCommission;

    @Schema(description = "律师收入(实付-平台抽成，下单预写/结算核对)")
    @TableField("practitioner_income")
    private BigDecimal practitionerIncome;

    @Schema(description = "一级分佣金额(下单预写/结算核对)")
    @TableField("first_commission")
    private BigDecimal firstCommission;

    @Schema(description = "二级分佣金额(下单预写/结算核对)")
    @TableField("second_commission")
    private BigDecimal secondCommission;

    @Schema(description = "管理端运营备注")
    @TableField("admin_remark")
    private String adminRemark;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
