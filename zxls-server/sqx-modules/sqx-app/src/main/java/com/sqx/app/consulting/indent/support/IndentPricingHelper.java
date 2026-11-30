package com.sqx.app.consulting.indent.support;

import com.sqx.app.consulting.common.enums.ConsultType;
import com.sqx.app.consulting.coupon.domain.entity.CouponUser;
import com.sqx.app.consulting.indent.domain.vo.IndentPreviewVo;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 订单计价：会员折扣 + 优惠券抵扣
 */
public final class IndentPricingHelper {

    /** 默认会员折扣率（8.8折），可被 sys_config.biz_vip_discount_rate 覆盖 */
    public static final BigDecimal DEFAULT_VIP_DISCOUNT_RATE = new BigDecimal("0.88");

    private IndentPricingHelper() {
    }

    public static BigDecimal resolveOriginalAmount(Practitioner practitioner, Integer consultType) {
        if (Objects.equals(consultType, ConsultType.GRAPHIC.getCode())) {
            return nullSafe(practitioner.getGraphicPrice());
        }
        if (Objects.equals(consultType, ConsultType.PHONE.getCode())) {
            return nullSafe(practitioner.getPhonePrice());
        }
        return BigDecimal.ZERO;
    }

    public static IndentPreviewVo calculate(BigDecimal originalAmount, boolean isVip, CouponUser coupon) {
        return calculate(originalAmount, isVip, coupon, DEFAULT_VIP_DISCOUNT_RATE);
    }

    public static IndentPreviewVo calculate(BigDecimal originalAmount, boolean isVip, CouponUser coupon,
                                           BigDecimal vipDiscountRate) {
        IndentPreviewVo vo = new IndentPreviewVo();
        vo.setOriginalAmount(originalAmount);
        vo.setIsVip(isVip);

        BigDecimal afterVip = originalAmount;
        BigDecimal vipDiscount = BigDecimal.ZERO;
        BigDecimal rate = normalizeDiscountRate(vipDiscountRate);
        if (isVip && originalAmount.compareTo(BigDecimal.ZERO) > 0 && rate.compareTo(BigDecimal.ONE) < 0) {
            afterVip = originalAmount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
            vipDiscount = originalAmount.subtract(afterVip);
        }
        vo.setVipDiscountAmount(vipDiscount);

        BigDecimal couponAmount = BigDecimal.ZERO;
        if (coupon != null && isCouponApplicable(coupon, afterVip, LocalDateTime.now())) {
            couponAmount = nullSafe(coupon.getAmount());
            if (couponAmount.compareTo(afterVip) > 0) {
                couponAmount = afterVip;
            }
        }
        vo.setCouponAmount(couponAmount);

        BigDecimal payAmount = afterVip.subtract(couponAmount);
        if (payAmount.compareTo(BigDecimal.ZERO) < 0) {
            payAmount = BigDecimal.ZERO;
        }
        vo.setPayAmount(payAmount.setScale(2, RoundingMode.HALF_UP));
        return vo;
    }

    /**
     * 解析折扣率：支持 0.88 / 88 / 8.8折；非法则回落默认。
     */
    public static BigDecimal parseDiscountRate(String raw) {
        if (StringUtils.isBlank(raw)) {
            return DEFAULT_VIP_DISCOUNT_RATE;
        }
        String text = raw.trim()
                .replace("折", "")
                .replace("%", "")
                .replace("％", "");
        try {
            BigDecimal value = new BigDecimal(text);
            if (value.compareTo(BigDecimal.ONE) > 0 && value.compareTo(new BigDecimal("10")) <= 0) {
                // 8.8 → 0.88
                value = value.divide(BigDecimal.TEN, 4, RoundingMode.HALF_UP);
            } else if (value.compareTo(new BigDecimal("10")) > 0 && value.compareTo(new BigDecimal("100")) <= 0) {
                // 88 → 0.88
                value = value.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
            }
            return normalizeDiscountRate(value);
        } catch (Exception ignored) {
            return DEFAULT_VIP_DISCOUNT_RATE;
        }
    }

    public static BigDecimal normalizeDiscountRate(BigDecimal rate) {
        if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0 || rate.compareTo(BigDecimal.ONE) > 0) {
            return DEFAULT_VIP_DISCOUNT_RATE;
        }
        return rate.setScale(4, RoundingMode.HALF_UP);
    }

    private static boolean isCouponApplicable(CouponUser coupon, BigDecimal amountAfterVip, LocalDateTime now) {
        if (coupon == null || !Objects.equals(coupon.getStatus(), 0)) {
            return false;
        }
        if (coupon.getLockedOrderId() != null) {
            return false;
        }
        if (coupon.getExpireTime() != null && !coupon.getExpireTime().isAfter(now)) {
            return false;
        }
        if (coupon.getStartTime() != null && now.isBefore(coupon.getStartTime())) {
            return false;
        }
        BigDecimal threshold = coupon.getThreshold() == null ? BigDecimal.ZERO : coupon.getThreshold();
        return amountAfterVip.compareTo(threshold) >= 0;
    }

    private static BigDecimal nullSafe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
