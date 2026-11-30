package com.sqx.app.consulting.indent.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.indent.domain.bo.IndentCancelBo;
import com.sqx.app.consulting.indent.domain.bo.IndentCreateBo;
import com.sqx.app.consulting.indent.domain.bo.IndentMyConsultingPageBo;
import com.sqx.app.consulting.indent.domain.bo.IndentOrderActionBo;
import com.sqx.app.consulting.indent.domain.bo.IndentPayBo;
import com.sqx.app.consulting.indent.domain.bo.IndentPreviewBo;
import com.sqx.app.consulting.indent.domain.bo.IndentPractitionerPageBo;
import com.sqx.app.consulting.indent.domain.bo.IndentRefundApplyBo;
import com.sqx.app.consulting.indent.domain.bo.IndentUserPageBo;
import com.sqx.app.consulting.indent.domain.vo.IndentCardVo;
import com.sqx.app.consulting.indent.domain.vo.IndentCreateVo;
import com.sqx.app.consulting.indent.domain.vo.IndentInfoVo;
import com.sqx.app.consulting.indent.domain.vo.IndentPayResultVo;
import com.sqx.app.consulting.indent.domain.vo.IndentPractitionerCardVo;
import com.sqx.app.consulting.indent.domain.vo.IndentPreviewVo;
import com.sqx.app.consulting.indent.domain.vo.IndentStartVo;

/**
 * 订单业务（§4.9 核心闭环）
 */
public interface IndentBizService {

    IndentPreviewVo preview(IndentPreviewBo bo, Long userId);

    IndentCreateVo create(IndentCreateBo bo, Long userId);

    String pay(IndentPayBo bo, Long userId);

    IndentPayResultVo payResult(Long orderId, Long userId);

    /**
     * 支付成功回调业务处理（幂等）
     */
    void onPaymentSuccess(String orderNo, String tradeNo);

    /**
     * 按商户订单号尝试处理支付成功（幂等，订单不存在返回 false）
     */
    boolean tryOnPaymentSuccess(String orderNo, String tradeNo);

    /**
     * 关闭超时未付款订单（0→5），解锁券与时段
     */
    void closeExpiredUnpaidOrders();

    IPage<IndentCardVo> userPage(IndentUserPageBo bo, Long userId);

    IndentInfoVo getIndentInfo(Long orderId, Long indentId, Long userId);

    void cancel(IndentCancelBo bo, Long userId);

    void refundApply(IndentRefundApplyBo bo, Long userId);

    IPage<IndentCardVo> myConsultingPage(IndentMyConsultingPageBo bo, Long userId);

    IPage<IndentPractitionerCardVo> practitionerPage(IndentPractitionerPageBo bo, Long userId);

    IndentStartVo start(IndentOrderActionBo bo, Long userId);

    void finishIndent(IndentOrderActionBo bo, Long userId);
}
