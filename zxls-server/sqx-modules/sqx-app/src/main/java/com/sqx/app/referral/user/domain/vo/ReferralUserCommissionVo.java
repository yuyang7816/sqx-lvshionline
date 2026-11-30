package com.sqx.app.referral.user.domain.vo;

import com.sqx.app.referral.user.domain.entity.ReferralUserCommission;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 用户佣金信息（§4.15.1）
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ReferralUserCommissionVo extends ReferralUserCommission {

    @Schema(description = "邀请码")
    private String invitationCode;

    @Schema(description = "累计邀请人数（一级）")
    private Long inviteCount;

    @Schema(description = "一级邀请人数")
    private Long firstInviteCount;

    @Schema(description = "二级邀请人数")
    private Long secondInviteCount;

    @Schema(description = "累计佣金")
    private BigDecimal totalCommission;

    @Schema(description = "分销规则说明")
    private String ruleDesc;

    @Schema(description = "一级分佣比例")
    private BigDecimal zhiRate;

    @Schema(description = "二级分佣比例")
    private BigDecimal feiRate;

    @Schema(description = "分销收益（可提现）")
    private BigDecimal inviteMoney;
}
