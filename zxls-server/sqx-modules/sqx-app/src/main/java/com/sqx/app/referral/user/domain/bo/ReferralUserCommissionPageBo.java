package com.sqx.app.referral.user.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户佣金分页
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ReferralUserCommissionPageBo extends PageParam {

    @Schema(description = "关键词（手机号/用户名）")
    private String keyword;
}
