package com.sqx.app.consulting.indent.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 管理端退款审核列表/详情 VO
 */
@Data
public class IndentRefundAuditVo {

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

    @Schema(description = "咨询类型 consultType")
    private Integer consultType;

    @Schema(description = "咨询类型文案")
    private String consultTypeText;

    @Schema(description = "当事人姓名")
    private String patientName;

    @Schema(description = "实付金额")
    private BigDecimal payAmount;

    @Schema(description = "支付渠道")
    private String payChannel;

    @Schema(description = "支付渠道文案")
    private String payChannelText;

    @Schema(description = "渠道交易号")
    private String payTradeNo;

    @Schema(description = "商户退款单号")
    private String refundNo;

    @Schema(description = "渠道退款单号")
    private String refundTradeNo;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "退款时间")
    private LocalDateTime refundTime;

    @Schema(description = "问题描述")
    private String description;

    @Schema(description = "用户退款申请原因")
    private String refundReason;

    @Schema(description = "管理端拒绝退款原因")
    private String refundRejectReason;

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
