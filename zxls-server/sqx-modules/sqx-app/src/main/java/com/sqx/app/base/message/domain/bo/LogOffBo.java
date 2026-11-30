package com.sqx.app.base.message.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 标准注销入参
 */
@Data
public class LogOffBo {

    @Schema(description = "注销原因")
    private String reason;

    @Schema(description = "是否同意协议")
    private Boolean agreeFlag;
}
