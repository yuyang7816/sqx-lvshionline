package com.sqx.app.referral.commission.service;

import com.sqx.app.referral.commission.domain.ReferralCommissionSplit;

import java.math.BigDecimal;

/**
 * 业务完成后的分销分佣
 */
public interface ReferralSettleService {

    /**
     * 按实付与买家邀请关系计算咨询订单分佣拆分（下单预写 / 结算核对共用）
     */
    ReferralCommissionSplit computeIndentSplit(Long buyerUserId, BigDecimal payAmount);

    /**
     * 咨询订单完成后分佣（图文/电话）；会按最新规则核对并回写订单上的分佣字段
     */
    void settleIndent(Long buyerUserId, Long orderId, BigDecimal payAmount, String orderNo);

    /**
     * 会员购买完成后分佣
     */
    void settleVip(Long buyerUserId, Long vipOrderId, BigDecimal payAmount, String orderNo);
}
