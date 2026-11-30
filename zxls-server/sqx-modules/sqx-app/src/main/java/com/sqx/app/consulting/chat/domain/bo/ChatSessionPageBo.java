package com.sqx.app.consulting.chat.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 会话列表（§4.11.1）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ChatSessionPageBo extends PageParam {

    @Schema(description = "搜索关键词：对方姓名/摘要/订单号")
    private String keyword;

    @Schema(description = "仅看未读：true 时 unreadCount>0")
    private Boolean unread;

    @Schema(description = "视角：user 用户端 / practitioner 律师端；空=两端合并（兼容）")
    private String viewerRole;
}
