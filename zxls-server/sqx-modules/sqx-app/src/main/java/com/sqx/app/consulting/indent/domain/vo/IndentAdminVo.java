package com.sqx.app.consulting.indent.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 管理端订单全量列表/详情 VO
 */
@Data
public class IndentAdminVo {

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "订单状态 orderStatus")
    private Integer orderStatus;

    @Schema(description = "订单状态文案")
    private String orderStatusText;

    @Schema(description = "下单用户ID")
    private Long userId;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "用户昵称")
    private String userName;

    @Schema(description = "律师ID")
    private Long practitionerId;

    @Schema(description = "律师姓名")
    private String practitionerName;

    @Schema(description = "律师手机号")
    private String practitionerPhone;

    @Schema(description = "咨询类型 consultType")
    private Integer consultType;

    @Schema(description = "咨询类型文案")
    private String consultTypeText;

    @Schema(description = "当事人档案ID")
    private Long profileId;

    @Schema(description = "当事人姓名")
    private String patientName;

    @Schema(description = "会话ID")
    private Long sessionId;

    @Schema(description = "原价")
    private BigDecimal originalAmount;

    @Schema(description = "实付金额")
    private BigDecimal payAmount;

    @Schema(description = "平台抽成金额")
    private BigDecimal platformCommission;

    @Schema(description = "律师收入")
    private BigDecimal practitionerIncome;

    @Schema(description = "一级分佣金额")
    private BigDecimal firstCommission;

    @Schema(description = "二级分佣金额")
    private BigDecimal secondCommission;

    @Schema(description = "结算状态：0未结算 1已结算")
    private Integer settlementStatus;

    @Schema(description = "结算状态文案")
    private String settlementStatusText;

    @Schema(description = "支付渠道")
    private String payChannel;

    @Schema(description = "支付渠道文案")
    private String payChannelText;

    @Schema(description = "渠道交易号")
    private String payTradeNo;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "支付时间")
    private LocalDateTime payTime;

    @Schema(description = "优惠券抵扣金额")
    private BigDecimal couponAmount;

    @Schema(description = "会员折扣金额")
    private BigDecimal vipDiscountAmount;

    @Schema(description = "问题描述")
    private String description;

    @Schema(description = "图片 JSON 数组")
    private String imagesJson;

    @Schema(description = "用户退款申请原因")
    private String refundReason;

    @Schema(description = "管理端拒绝退款原因")
    private String refundRejectReason;

    @Schema(description = "商户退款单号")
    private String refundNo;

    @Schema(description = "渠道退款单号")
    private String refundTradeNo;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "退款时间")
    private LocalDateTime refundTime;

    @Schema(description = "管理端运营备注")
    private String adminRemark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "预约时间")
    private LocalDateTime appointTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "下单时间")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
