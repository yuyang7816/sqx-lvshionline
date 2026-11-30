package com.sqx.app.base.pay.record.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.pay.record.domain.bo.PayRecordPageBo;
import com.sqx.app.base.pay.record.domain.entity.PayRecord;
import com.sqx.app.base.pay.record.domain.vo.PayRecordVo;

import java.math.BigDecimal;

public interface PayRecordService {

    PayRecord createOrUpdatePendingPay(Long userId, String bizType, Long bizId, String orderNo,
                                       String channel, String tradeType, BigDecimal amount);

    PayRecord createOrUpdatePendingPay(Long userId, String bizType, Long bizId, String orderNo,
                                       String channel, String tradeType, BigDecimal amount, Integer detailRole);

    void markPaySuccess(String orderNo, String channel, String tradeNo);

    void markPayFail(String orderNo);

    PayRecord saveRefundSuccess(Long userId, String bizType, Long bizId, String orderNo, String refundNo,
                                String channel, BigDecimal amount, String tradeNo);

    PayRecord findPendingRecharge(String orderNo);

    IPage<PayRecordVo> pageInfo(PayRecordPageBo bo);
}
