package com.sqx.app.consulting.appointment.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 预约详情 VO（§4.10.3）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AppointmentInfoVo extends AppointmentCardVo {

    @Schema(description = "订单状态 orderStatus")
    private Integer orderStatus;

    @Schema(description = "会话ID")
    private Long sessionId;

    @Schema(description = "是否可改期")
    private Boolean canChangeTime;

    @Schema(description = "是否可开始咨询")
    private Boolean canStart;
}
