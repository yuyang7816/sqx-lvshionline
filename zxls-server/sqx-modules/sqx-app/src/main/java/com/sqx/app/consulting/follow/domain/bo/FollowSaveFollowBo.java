package com.sqx.app.consulting.follow.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 关注/取消关注（会话页兼容 §4.4.1b）
 */
@Data
public class FollowSaveFollowBo {

    @Schema(description = "对方用户ID（律师 userId）")
    private Long byUserId;
}
