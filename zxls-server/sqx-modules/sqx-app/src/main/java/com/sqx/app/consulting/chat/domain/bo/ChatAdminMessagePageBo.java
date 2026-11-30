package com.sqx.app.consulting.chat.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * 管理端消息分页
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ChatAdminMessagePageBo extends PageParam {

    @NotNull(message = "会话ID不能为空")
    @Schema(description = "会话ID")
    private Long sessionId;
}
