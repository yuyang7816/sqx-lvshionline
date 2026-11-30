package com.sqx.app.consulting.follow.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 关注/取消关注（详情页 §4.4.1）
 */
@Data
public class UserFollowSaveBo {

    @Schema(description = "律师ID（与 targetUserId 二选一）")
    private Long practitionerId;

    @Schema(description = "律师关联用户ID（Info.vue 现网字段 targetUserId）")
    private Long targetUserId;

    @Schema(description = "当前用户ID（前端可能传，后端以 token 为准）")
    private Long userId;
}
