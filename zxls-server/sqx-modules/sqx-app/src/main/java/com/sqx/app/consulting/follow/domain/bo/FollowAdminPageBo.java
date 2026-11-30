package com.sqx.app.consulting.follow.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class FollowAdminPageBo extends PageParam {

    @Schema(description = "用户ID（查该用户关注了谁）")
    private Long userId;

    @Schema(description = "律师ID（查谁关注了该律师）")
    private Long practitionerId;

    @Schema(description = "用户手机号")
    private String phone;
}
