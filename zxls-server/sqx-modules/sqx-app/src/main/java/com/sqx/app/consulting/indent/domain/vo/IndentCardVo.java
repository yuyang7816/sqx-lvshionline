package com.sqx.app.consulting.indent.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单卡片 VO（§4.9.6 / §4.9.10）
 */
@Data
public class IndentCardVo {

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "订单状态 orderStatus")
    private Integer orderStatus;

    @Schema(description = "订单状态文案")
    private String orderStatusText;

    @Schema(description = "律师ID")
    private Long practitionerId;

    @Schema(description = "律师姓名")
    private String practitionerName;

    @Schema(description = "律师头像")
    private String practitionerAvatar;

    @Schema(description = "问题描述摘要")
    private String description;

    @Schema(description = "当事人姓名")
    private String patientName;

    @Schema(description = "当事人性别")
    private Integer patientSex;

    @Schema(description = "当事人年龄")
    private Integer patientAge;

    @Schema(description = "实付金额")
    private BigDecimal payAmount;

    @Schema(description = "咨询类型 consultType")
    private Integer consultType;

    @Schema(description = "咨询类型文案")
    private String consultTypeText;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "预约时间")
    private LocalDateTime appointTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "下单时间")
    private LocalDateTime createTime;

    @Schema(description = "完整可拨号号码（仅电话单且 status∈{1,2}）")
    private String phoneNumber;

    @Schema(description = "电话脱敏展示")
    private String phoneMask;

    @Schema(description = "会话ID")
    private Long sessionId;

    @Schema(description = "可操作按钮编码")
    private List<String> buttons = new ArrayList<>();
}
