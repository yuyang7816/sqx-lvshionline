package com.sqx.app.consulting.appointment.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约列表卡片 VO（§4.10.2）
 */
@Data
public class AppointmentCardVo {

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "预约时段 HH:mm")
    private String time;

    @Schema(description = "擅长领域分类（展示用）")
    private String category;

    @Schema(description = "法律分类名称")
    private String troubleName;

    @Schema(description = "咨询类型 consultType")
    private Integer consultType;

    @Schema(description = "咨询类型文案")
    private String consultTypeText;

    @Schema(description = "订单状态 orderStatus")
    private Integer orderStatus;

    @Schema(description = "剩余时间文案，如 20min / 可开始 / 咨询中")
    private String leftText;

    @Schema(description = "剩余分钟数")
    private Long leftMinutes;

    @Schema(description = "当事人姓名")
    private String userName;

    @Schema(description = "当事人性别 1男 2女")
    private Integer userSex;

    @Schema(description = "当事人年龄")
    private Integer userAge;

    @Schema(description = "用户头像")
    private String userAvatar;

    @Schema(description = "问题描述")
    private String description;

    @Schema(description = "情况图片 URL 列表")
    private List<String> imageUrls;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "预约时间")
    private LocalDateTime appointTime;

    @Schema(description = "电话咨询时委托人手机号")
    private String phoneNumber;
}
