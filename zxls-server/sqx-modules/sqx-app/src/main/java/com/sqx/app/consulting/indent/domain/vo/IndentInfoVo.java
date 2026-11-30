package com.sqx.app.consulting.indent.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单详情 VO（§4.9.7 会话顶卡 + 履约）
 */
@Data
public class IndentInfoVo {

    @Schema(description = "订单ID（msgInfo indentId）")
    private Long indentId;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单号（msgInfo indentNumber）")
    private String indentNumber;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "订单状态 orderStatus")
    private Integer orderStatus;

    @Schema(description = "咨询类型 consultType")
    private Integer consultType;

    @Schema(description = "咨询类型文案")
    private String consultTypeText;

    @Schema(description = "会话持续小时数")
    private Integer effectiveTime;

    @Schema(description = "律师姓名（msgInfo doctorName）")
    private String doctorName;

    @Schema(description = "律师职称（msgInfo doctorTitle）")
    private String doctorTitle;

    @Schema(description = "律师头像（msgInfo realAvatar）")
    private String realAvatar;

    @Schema(description = "科室/擅长（msgInfo departmentName，可空）")
    private String departmentName;

    @Schema(description = "机构等级（可空）")
    private String hospitalLevel;

    @Schema(description = "机构名称（可空）")
    private String hospitalName;

    @Schema(description = "综合评分")
    private BigDecimal finalScore;

    @Schema(description = "服务人次")
    private Integer serviceCount;

    @Schema(description = "在线状态 shopState")
    private Integer shopState;

    @Schema(description = "在线状态 onlineStatus")
    private Integer onlineStatus;

    @Schema(description = "是否已关注")
    private Boolean follow;

    @Schema(description = "律师用户ID（关注 byUserId / riderUserId）")
    private Long riderUserId;

    @Schema(description = "律师用户ID")
    private Long practitionerUserId;

    @Schema(description = "律师ID（跳转详情页）")
    private Long practitionerId;

    @Schema(description = "问题描述")
    private String description;

    @Schema(description = "情况图片 URL 列表")
    private List<String> images;

    @Schema(description = "当事人姓名")
    private String patientName;

    @Schema(description = "当事人性别")
    private Integer patientSex;

    @Schema(description = "当事人年龄")
    private Integer patientAge;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "预约时间")
    private LocalDateTime appointTime;

    @Schema(description = "完整可拨号号码（电话单且待咨询/咨询中）")
    private String phoneNumber;

    @Schema(description = "支付渠道")
    private String payChannel;

    @Schema(description = "支付渠道文案")
    private String payChannelText;

    @Schema(description = "实付金额")
    private BigDecimal payAmount;

    @Schema(description = "原价")
    private BigDecimal originalAmount;

    @Schema(description = "订单状态文案")
    private String orderStatusText;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "下单时间")
    private LocalDateTime createTime;

    @Schema(description = "用户可操作按钮编码")
    private List<String> buttons;

    @Schema(description = "电话脱敏")
    private String phoneMask;

    @Schema(description = "已评价对象（文档 evaluateObj）")
    private IndentEvaluateBriefVo evaluateObj;

    @Schema(description = "已评价对象（msgInfo evaluate 兼容）")
    private IndentEvaluateBriefVo evaluate;

    @Schema(description = "会话状态：1进行中 0已结束（与 getChatStatus 一致）")
    private Integer chatStatus;

    @Schema(description = "会话ID")
    private Long sessionId;

    @Schema(description = "视角：user 用户 / practitioner 律师")
    private String viewRole;

    @Schema(description = "委托人头像（律师视角顶栏）")
    private String patientAvatar;
}
