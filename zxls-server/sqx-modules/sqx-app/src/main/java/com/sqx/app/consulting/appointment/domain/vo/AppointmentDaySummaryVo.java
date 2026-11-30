package com.sqx.app.consulting.appointment.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 按日预约汇总 VO（§4.10.1）
 */
@Data
public class AppointmentDaySummaryVo {

    @Schema(description = "日期 yyyy-MM-dd")
    private String date;

    @Schema(description = "日期展示文案，如今日/明天/8月3日")
    private String dateLabel;

    @Schema(description = "卡片标题，如今日预约咨询")
    private String title;

    @Schema(description = "当日预约人数")
    private Integer count;

    @Schema(description = "来访用户头像列表")
    private List<String> avatars;
}
