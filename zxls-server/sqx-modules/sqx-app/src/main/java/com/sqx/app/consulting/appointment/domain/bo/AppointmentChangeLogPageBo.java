package com.sqx.app.consulting.appointment.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理端预约改期日志分页
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AppointmentChangeLogPageBo extends PageParam {

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "用户手机号")
    private String phone;

    @Schema(description = "律师ID")
    private Long practitionerId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "操作人类型 practitioner/admin")
    private String operatorType;
}
