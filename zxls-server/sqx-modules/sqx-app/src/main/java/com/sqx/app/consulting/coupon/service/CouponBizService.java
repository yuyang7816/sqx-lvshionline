package com.sqx.app.consulting.coupon.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.coupon.domain.bo.CouponAvailableBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponMyPageBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponReceiveBo;
import com.sqx.app.consulting.coupon.domain.vo.CouponAvailableVo;
import com.sqx.app.consulting.coupon.domain.vo.CouponClaimableVo;
import com.sqx.app.consulting.coupon.domain.vo.CouponMyPageVo;
import com.sqx.app.consulting.coupon.domain.vo.CouponReceiveVo;

import java.util.List;

/**
 * 优惠券业务（§4.7）
 */
public interface CouponBizService {

    IPage<CouponMyPageVo> myPage(CouponMyPageBo bo, Long userId);

    CouponAvailableVo available(CouponAvailableBo bo, Long userId);

    /**
     * 领券中心：可领模板列表（含会员专属）
     */
    List<CouponClaimableVo> claimable(Long userId);

    CouponReceiveVo receive(CouponReceiveBo bo, Long userId);

    /**
     * 核销优惠券（订单支付成功后调用，M09 对接）
     */
    void markUsed(Long couponUserId, Long userId);

    /**
     * 锁定优惠券（建单待付款占用）
     */
    void lockCoupon(Long couponUserId, Long userId, Long orderId);

    /**
     * 解锁优惠券（取消/超时关单，未支付占用）
     */
    void unlockCoupon(Long couponUserId, Long userId);

    /**
     * 退还优惠券：未支付解锁；已支付退款/取消后由已使用恢复为未使用（过期则标为已过期）
     */
    void restoreCoupon(Long couponUserId, Long userId);

    /**
     * 校验券可用于指定订单计价
     */
    void validateCouponForOrder(Long couponUserId, Long userId, Integer consultType, java.math.BigDecimal originalAmount);

    /**
     * 扫描已到期但仍为「未使用」的优惠券，批量改为已过期
     *
     * @return 本次处理条数
     */
    int closeExpiredCoupons();
}
