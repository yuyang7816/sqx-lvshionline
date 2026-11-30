package com.sqx.app.consulting.indent.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 开始咨询出参（§4.9.12）
 */
@Data
public class IndentStartVo {

    @Schema(description = "会话ID")
    private Long sessionId;
}
