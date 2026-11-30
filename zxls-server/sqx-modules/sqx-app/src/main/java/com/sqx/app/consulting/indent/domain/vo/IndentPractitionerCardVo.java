package com.sqx.app.consulting.indent.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 律师侧咨询列表卡片（§4.9.11）
 */
@Data
public class IndentPractitionerCardVo {

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "会话ID")
    private Long sessionId;

    @Schema(description = "用户头像")
    private String userAvatar;

    @Schema(description = "用户姓名（当事人）")
    private String userName;

    @Schema(description = "当事人年龄")
    private Integer userAge;

    @Schema(description = "当事人性别")
    private Integer userSex;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "预约/下单日期")
    private LocalDateTime appointTime;

    @Schema(description = "咨询类型 consultType")
    private Integer consultType;

    @Schema(description = "咨询类型文案")
    private String consultTypeText;

    @Schema(description = "订单状态 orderStatus")
    private Integer orderStatus;

    @Schema(description = "状态文案")
    private String statusText;

    @Schema(description = "状态色值（前端展示）")
    private String statusColor;

    @Schema(description = "问题描述摘要")
    private String description;

    @Schema(description = "评价星级 1-5，未评为空")
    private Integer evaluateStar;

    @Schema(description = "满意度文案（已咨询 Tab 右侧标签）")
    private String satisfactionText;

    @Schema(description = "电话咨询时委托人手机号")
    private String phoneNumber;
}
