package com.sqx.app.consulting.chat.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.sqx.app.consulting.indent.domain.vo.IndentEvaluateBriefVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 会话详情头（§4.11.2 / §4.11.8）
 */
@Data
public class ChatSessionInfoVo {

    @Schema(description = "视角：user 用户 / practitioner 律师")
    private String viewRole;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "会话ID")
    private Long sessionId;

    @Schema(description = "订单状态 orderStatus")
    private Integer orderStatus;

    @Schema(description = "咨询类型 consultType")
    private Integer consultType;

    @Schema(description = "咨询类型文案")
    private String consultTypeText;

    @Schema(description = "法律分类名称")
    private String troubleName;

    @Schema(description = "问题描述")
    private String description;

    @Schema(description = "情况图片 URL 列表")
    private List<String> images;

    @Schema(description = "会话持续小时数")
    private Integer effectiveTime;

    @Schema(description = "律师姓名")
    private String practitionerName;

    @Schema(description = "律师头像")
    private String practitionerAvatar;

    @Schema(description = "律师职称")
    private String practitionerTitle;

    @Schema(description = "综合评分")
    private BigDecimal score;

    @Schema(description = "服务人次")
    private Integer serviceCount;

    @Schema(description = "在线状态 online")
    private Integer online;

    @Schema(description = "是否已关注")
    private Boolean follow;

    @Schema(description = "委托人姓名")
    private String visitorName;

    @Schema(description = "委托人年龄")
    private Integer visitorAge;

    @Schema(description = "委托人性别")
    private Integer visitorSex;

    @Schema(description = "评价状态：0未评 1已评")
    private Integer evaluateStatus;

    @Schema(description = "评价信息（用户视角）")
    private IndentEvaluateBriefVo evaluateInfo;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "预约时间")
    private LocalDateTime appointTime;
}
