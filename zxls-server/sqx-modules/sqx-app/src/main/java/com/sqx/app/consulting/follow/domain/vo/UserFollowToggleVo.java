package com.sqx.app.consulting.follow.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 切换关注出参（§4.4.1）
 */
@Data
public class UserFollowToggleVo {

    @Schema(description = "切换后是否已关注")
    private Boolean follow;

    @Schema(description = "该律师当前关注总数")
    private Long followCount;
}
