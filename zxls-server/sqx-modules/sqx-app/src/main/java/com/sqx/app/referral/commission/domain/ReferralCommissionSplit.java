package com.sqx.app.referral.commission.domain;

import com.sqx.app.base.user.domain.entity.UserEntity;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 咨询订单分账拆分结果（下单预写 / 结算核对共用）
 */
@Data
public class ReferralCommissionSplit {

    /** 平台抽成池（实付 × 平台比例） */
    private BigDecimal platformAmount = BigDecimal.ZERO;
    /** 律师收入（实付 − 平台抽成） */
    private BigDecimal practitionerIncome = BigDecimal.ZERO;
    private BigDecimal firstAmount = BigDecimal.ZERO;
    private BigDecimal secondAmount = BigDecimal.ZERO;
    private BigDecimal firstRate = BigDecimal.ZERO;
    private BigDecimal secondRate = BigDecimal.ZERO;
    private UserEntity firstBeneficiary;
    private UserEntity secondBeneficiary;
}
