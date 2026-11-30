package com.sqx.app.consulting.appointment.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 单个可约时段（§4.8.1）
 */
@Data
public class ScheduleSlotVo {

    @Schema(description = "时段 HH:mm")
    private String time;

    @Schema(description = "完整开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @Schema(description = "是否可选")
    private Boolean enabled;
}
