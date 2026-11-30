package com.sqx.app.vip.order.service;

import com.sqx.app.base.pay.domain.BusinessParam;
import com.sqx.app.vip.common.enums.VipTargetRole;
import com.sqx.app.vip.order.domain.bo.VipOrderCreateAndPayBo;
import com.sqx.app.vip.order.domain.vo.VipMyInfoVo;
import com.sqx.app.vip.order.domain.vo.VipOrderCreateAndPayVo;
import com.sqx.app.vip.order.domain.vo.VipOrderPayResultVo;

/**
 * 会员购买/开通业务
 */
public interface VipBizService {

    VipOrderCreateAndPayVo createAndPay(VipOrderCreateAndPayBo bo, Long userId);

    VipOrderCreateAndPayVo createAndPay(VipOrderCreateAndPayBo bo, Long userId, VipTargetRole expectedRole);

    /**
     * 支付回调处理；若订单号属于会员订单则处理并返回 true
     */
    boolean tryOnPaymentSuccess(String orderNo, String tradeNo);

    /**
     * 查询会员订单支付结果（用于前端轮询）
     */
    VipOrderPayResultVo payResult(Long orderId, Long userId);

    /**
     * 关闭超时未支付的会员订单
     */
    void closeExpiredUnpaidOrders();

    VipMyInfoVo myInfo(Long userId);

    VipMyInfoVo myInfo(Long userId, VipTargetRole targetRole);

    void validatePayParam(BusinessParam param);
}
