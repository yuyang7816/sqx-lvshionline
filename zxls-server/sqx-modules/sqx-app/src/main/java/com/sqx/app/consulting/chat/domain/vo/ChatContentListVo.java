package com.sqx.app.consulting.chat.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 历史消息列表（前端 selectChatContent 兼容 data.list）
 */
@Data
public class ChatContentListVo {

    @Schema(description = "消息列表（msgInfo 使用 list 字段）")
    private List<ChatMessageVo> list;

    @Schema(description = "总条数")
    private Long total;
}
