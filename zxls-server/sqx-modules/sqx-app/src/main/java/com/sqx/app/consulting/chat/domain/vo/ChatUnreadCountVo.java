package com.sqx.app.consulting.chat.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 消息 Tab 未读汇总（用户端 / 律师端分列）
 */
@Getter
@Setter
@Schema(name = "ChatUnreadCountVo", description = "未读消息数")
public class ChatUnreadCountVo {

    @Schema(description = "用户视角咨询会话未读")
    private Integer userUnread;

    @Schema(description = "律师视角咨询会话未读")
    private Integer practitionerUnread;

    @Schema(description = "当前账号在全部可见会话中的咨询未读合计（按每条会话角色汇总，供兼容）")
    private Integer chatUnread;

    @Schema(description = "系统通知未读合计（用户端+律师端）")
    private Integer noticeUnread;

    @Schema(description = "用户端系统通知未读")
    private Integer userNoticeUnread;

    @Schema(description = "律师端系统通知未读")
    private Integer practitionerNoticeUnread;
}
