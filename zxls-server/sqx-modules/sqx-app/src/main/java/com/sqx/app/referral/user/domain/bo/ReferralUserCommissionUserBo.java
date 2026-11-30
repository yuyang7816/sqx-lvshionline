package com.sqx.app.referral.user.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 用户佣金信息查询（按用户ID）
 */
@Data
public class ReferralUserCommissionUserBo {

    @NotNull(message = "用户ID不能为空")
    @Schema(description = "用户ID")
    private Long userId;
}
