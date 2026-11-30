package com.sqx.app.consulting.practitioner.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 律师上下线入参
 */
@Data
public class PractitionerOnlineStatusBo {

    @NotNull(message = "在线状态不能为空")
    @Schema(description = "在线状态 0离线 1在线")
    private Integer onlineStatus;
}
