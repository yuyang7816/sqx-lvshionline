package com.sqx.app.consulting.follow.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 我的关注列表分页（§4.4.2）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MyFollowListBo extends PageParam {

    @Schema(description = "当前用户ID（前端可能传，后端以 token 为准）")
    private Long userId;
}
