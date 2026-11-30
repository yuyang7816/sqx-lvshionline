package com.sqx.app.referral.commission.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.consulting.indent.db.service.IIndentService;
import com.sqx.app.consulting.indent.domain.entity.Indent;
import com.sqx.app.consulting.notice.support.SystemNoticePublisher;
import com.sqx.app.referral.commission.db.service.IReferralCommissionService;
import com.sqx.app.referral.commission.domain.ReferralCommissionSplit;
import com.sqx.app.referral.commission.domain.entity.ReferralCommission;
import com.sqx.app.referral.commission.enums.ReferralCommissionType;
import com.sqx.app.referral.commission.service.ReferralSettleService;
import com.sqx.app.referral.constants.ReferralConstant;
import com.sqx.app.referral.user.db.service.IReferralUserCommissionService;
import com.sqx.app.referral.user.domain.entity.ReferralUserCommission;
import com.sqx.app.wallet.constants.WalletConstant;
import com.sqx.system.db.service.ISysConfigService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * 业务完成后分佣。
 * <p>
 * 方案 A：咨询订单一二级佣金从「平台抽成池」里出；
 * 会员订单整笔归平台，一二级从整笔实付中出（仍不超过实付）。
 * <p>
 * 咨询订单分佣金额在下单时预写到 indent，结算时按最新规则再计算并核对回写。
 */
@Slf4j
@Service
public class ReferralSettleServiceImpl implements ReferralSettleService {

    private static final int DIRECTION_IN = 1;

    @Resource
    private IUserService iUserService;
    @Resource
    private IIndentService iIndentService;
    @Resource
    private IReferralUserCommissionService iReferralUserCommissionService;
    @Resource
    private IReferralCommissionService iReferralCommissionService;
    @Resource
    private ISysConfigService iSysConfigService;
    @Resource
    private SystemNoticePublisher systemNoticePublisher;

    @Override
    public ReferralCommissionSplit computeIndentSplit(Long buyerUserId, BigDecimal payAmount) {
        BigDecimal platformPool = BigDecimal.ZERO;
        BigDecimal practitionerIncome = BigDecimal.ZERO;
        if (payAmount != null && payAmount.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal platformRate = resolvePlatformRate();
            platformPool = payAmount.multiply(platformRate).setScale(2, RoundingMode.HALF_UP);
            // 与钱包结算口径一致：实付 × (1 − 平台比例)
            practitionerIncome = payAmount.multiply(BigDecimal.ONE.subtract(platformRate))
                    .setScale(2, RoundingMode.HALF_UP);
        }
        ReferralCommissionSplit split = computeFromPool(buyerUserId, payAmount, platformPool);
        split.setPractitionerIncome(practitionerIncome);
        return split;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void settleIndent(Long buyerUserId, Long orderId, BigDecimal payAmount, String orderNo) {
        ReferralCommissionSplit split = computeIndentSplit(buyerUserId, payAmount);
        syncIndentCommission(orderId, split);
        grantSplit(split, orderId, orderNo, ReferralConstant.SOURCE_INDENT, "咨询订单");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void settleVip(Long buyerUserId, Long vipOrderId, BigDecimal payAmount, String orderNo) {
        // 会员整笔归平台：一二级从整笔实付中出
        ReferralCommissionSplit split = computeFromPool(buyerUserId, payAmount, payAmount);
        grantSplit(split, vipOrderId, orderNo, ReferralConstant.SOURCE_VIP, "会员订单");
    }

    private ReferralCommissionSplit computeFromPool(Long buyerUserId, BigDecimal payAmount,
                                                    BigDecimal commissionPool) {
        ReferralCommissionSplit split = new ReferralCommissionSplit();
        if (commissionPool == null) {
            commissionPool = BigDecimal.ZERO;
        }
        split.setPlatformAmount(commissionPool.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP));

        if (buyerUserId == null
                || payAmount == null || payAmount.compareTo(BigDecimal.ZERO) <= 0
                || commissionPool.compareTo(BigDecimal.ZERO) <= 0) {
            return split;
        }
        UserEntity buyer = iUserService.getById(buyerUserId);
        if (buyer == null) {
            return split;
        }

        UserEntity first = null;
        BigDecimal firstRate = BigDecimal.ZERO;
        BigDecimal firstDesired = BigDecimal.ZERO;
        if (StringUtils.isNotBlank(buyer.getSuperiorInvitationCode())) {
            first = findByInvitationCode(buyer.getSuperiorInvitationCode());
            if (first != null && !Objects.equals(first.getUserId(), buyerUserId)) {
                firstRate = resolveRate(first.getZhiRate(), ReferralConstant.FIRST_COMMISSION,
                        ReferralConstant.DEFAULT_FIRST_RATE);
                firstDesired = payAmount.multiply(firstRate).setScale(2, RoundingMode.HALF_UP);
            } else {
                first = null;
            }
        }

        UserEntity second = null;
        BigDecimal secondRate = BigDecimal.ZERO;
        BigDecimal secondDesired = BigDecimal.ZERO;
        if (StringUtils.isNotBlank(buyer.getSecondInvitationCode())) {
            second = findByInvitationCode(buyer.getSecondInvitationCode());
            if (second != null && !Objects.equals(second.getUserId(), buyerUserId)
                    && (buyer.getSuperiorInvitationCode() == null
                    || !buyer.getSuperiorInvitationCode().equalsIgnoreCase(buyer.getSecondInvitationCode()))) {
                secondRate = resolveRate(second.getFeiRate(), ReferralConstant.SECOND_COMMISSION,
                        ReferralConstant.DEFAULT_SECOND_RATE);
                secondDesired = payAmount.multiply(secondRate).setScale(2, RoundingMode.HALF_UP);
            } else {
                second = null;
            }
        }

        BigDecimal totalDesired = firstDesired.add(secondDesired);
        BigDecimal firstActual = firstDesired;
        BigDecimal secondActual = secondDesired;
        // 超出平台池则按比例压缩，保证一二级之和不超过平台抽成
        if (totalDesired.compareTo(commissionPool) > 0 && totalDesired.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal scale = commissionPool.divide(totalDesired, 8, RoundingMode.HALF_UP);
            firstActual = firstDesired.multiply(scale).setScale(2, RoundingMode.HALF_UP);
            secondActual = secondDesired.multiply(scale).setScale(2, RoundingMode.HALF_UP);
            BigDecimal sum = firstActual.add(secondActual);
            if (sum.compareTo(commissionPool) > 0 && secondActual.compareTo(BigDecimal.ZERO) > 0) {
                secondActual = commissionPool.subtract(firstActual).max(BigDecimal.ZERO);
            } else if (sum.compareTo(commissionPool) > 0) {
                firstActual = commissionPool;
            }
            log.info("一二级佣金超出平台池，已压缩 pool={} desired={} first={} second={}",
                    commissionPool, totalDesired, firstActual, secondActual);
        }

        split.setFirstBeneficiary(first);
        split.setSecondBeneficiary(second);
        split.setFirstRate(firstRate);
        split.setSecondRate(secondRate);
        split.setFirstAmount(first == null ? BigDecimal.ZERO : firstActual);
        split.setSecondAmount(second == null ? BigDecimal.ZERO : secondActual);
        return split;
    }

    private void syncIndentCommission(Long orderId, ReferralCommissionSplit split) {
        if (orderId == null || split == null) {
            return;
        }
        Indent existing = iIndentService.getById(orderId);
        if (existing == null) {
            return;
        }
        BigDecimal platform = nz(split.getPlatformAmount());
        BigDecimal practitionerIncome = nz(split.getPractitionerIncome());
        BigDecimal first = nz(split.getFirstAmount());
        BigDecimal second = nz(split.getSecondAmount());
        if (!amountEquals(existing.getPlatformCommission(), platform)
                || !amountEquals(existing.getPractitionerIncome(), practitionerIncome)
                || !amountEquals(existing.getFirstCommission(), first)
                || !amountEquals(existing.getSecondCommission(), second)) {
            log.info("结算核对分佣差异 orderId={} 预写=[{},{},{},{}] 实际=[{},{},{},{}]",
                    orderId,
                    existing.getPlatformCommission(), existing.getPractitionerIncome(),
                    existing.getFirstCommission(), existing.getSecondCommission(),
                    platform, practitionerIncome, first, second);
        }
        Indent update = new Indent();
        update.setId(orderId);
        update.setPlatformCommission(platform);
        update.setPractitionerIncome(practitionerIncome);
        update.setFirstCommission(first);
        update.setSecondCommission(second);
        iIndentService.updateById(update);
    }

    private void grantSplit(ReferralCommissionSplit split, Long orderId, String orderNo,
                            int sourceType, String bizLabel) {
        if (split == null) {
            return;
        }
        if (split.getFirstBeneficiary() != null) {
            grant(split.getFirstBeneficiary(), orderId, sourceType, ReferralConstant.LEVEL_FIRST,
                    split.getFirstRate(), split.getFirstAmount(),
                    bizLabel + "一级分佣(出自平台抽成)", orderNo);
        }
        if (split.getSecondBeneficiary() != null) {
            grant(split.getSecondBeneficiary(), orderId, sourceType, ReferralConstant.LEVEL_SECOND,
                    split.getSecondRate(), split.getSecondAmount(),
                    bizLabel + "二级分佣(出自平台抽成)", orderNo);
        }
    }

    private void grant(UserEntity beneficiary, Long orderId, int sourceType, int level,
                       BigDecimal rate, BigDecimal commission, String title, String orderNo) {
        if (beneficiary == null || beneficiary.getUserId() == null) {
            return;
        }
        if (commission == null || commission.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        if (alreadyGranted(beneficiary.getUserId(), orderId, sourceType, level)) {
            log.info("分佣幂等跳过 userId={} orderId={} sourceType={} level={}",
                    beneficiary.getUserId(), orderId, sourceType, level);
            return;
        }

        ensureCommissionAccount(beneficiary.getUserId());
        iReferralUserCommissionService.incr(beneficiary.getUserId(), commission);
        incrInviteMoney(beneficiary.getUserId(), commission);

        ReferralCommission record = new ReferralCommission();
        record.setUserId(beneficiary.getUserId());
        record.setOrderId(orderId);
        record.setSourceType(sourceType);
        record.setLevel(level);
        record.setRate(rate);
        record.setAmount(commission);
        record.setType(ReferralCommissionType.ORDER.getValue());
        record.setDirection(DIRECTION_IN);
        record.setTitle(title);
        record.setDescription(String.format("%s %s 分佣 ¥%s",
                StringUtils.defaultString(orderNo, String.valueOf(orderId)), title, commission.toPlainString()));
        iReferralCommissionService.save(record);
        systemNoticePublisher.notifyReferralReward(beneficiary.getUserId(), commission, orderId);
    }

    private boolean alreadyGranted(Long userId, Long orderId, int sourceType, int level) {
        return iReferralCommissionService.count(new LambdaQueryWrapper<ReferralCommission>()
                .eq(ReferralCommission::getUserId, userId)
                .eq(ReferralCommission::getOrderId, orderId)
                .eq(ReferralCommission::getSourceType, sourceType)
                .eq(ReferralCommission::getLevel, level)
                .eq(ReferralCommission::getType, ReferralCommissionType.ORDER.getValue())) > 0;
    }

    private void ensureCommissionAccount(Long userId) {
        ReferralUserCommission account = iReferralUserCommissionService.getByUserId(userId);
        if (account != null) {
            return;
        }
        ReferralUserCommission created = new ReferralUserCommission();
        created.setUserId(userId);
        created.setCommission(BigDecimal.ZERO);
        iReferralUserCommissionService.save(created);
    }

    private void incrInviteMoney(Long userId, BigDecimal amount) {
        iUserService.update(null, new LambdaUpdateWrapper<UserEntity>()
                .eq(UserEntity::getUserId, userId)
                .setSql("invite_money = IFNULL(invite_money, 0) + " + amount.toPlainString()));
    }

    private UserEntity findByInvitationCode(String code) {
        if (StringUtils.isBlank(code)) {
            return null;
        }
        return iUserService.getOne(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getInvitationCode, code.trim())
                .last("LIMIT 1"));
    }

    private BigDecimal resolvePlatformRate() {
        String raw = null;
        try {
            raw = iSysConfigService.getConfigValue(WalletConstant.PLATFORM_COMMISSION_RATE);
        } catch (Exception e) {
            log.warn("读取平台佣金比例失败", e);
        }
        if (StringUtils.isBlank(raw)) {
            raw = WalletConstant.DEFAULT_PLATFORM_COMMISSION_RATE;
        }
        try {
            BigDecimal rate = new BigDecimal(raw.trim());
            if (rate.compareTo(BigDecimal.ZERO) < 0) {
                return BigDecimal.ZERO;
            }
            if (rate.compareTo(BigDecimal.ONE) > 0) {
                return BigDecimal.ONE;
            }
            return rate;
        } catch (Exception e) {
            return new BigDecimal(WalletConstant.DEFAULT_PLATFORM_COMMISSION_RATE);
        }
    }

    private BigDecimal resolveRate(BigDecimal userRate, String configKey, String defaultVal) {
        if (userRate != null && userRate.compareTo(BigDecimal.ZERO) > 0) {
            return userRate;
        }
        String raw = null;
        try {
            raw = iSysConfigService.getConfigValue(configKey);
        } catch (Exception e) {
            log.warn("读取分佣比例配置失败 key={}", configKey, e);
        }
        if (StringUtils.isBlank(raw)) {
            raw = defaultVal;
        }
        try {
            return new BigDecimal(raw.trim());
        } catch (Exception e) {
            return new BigDecimal(defaultVal);
        }
    }

    private static BigDecimal nz(BigDecimal v) {
        return v == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : v.setScale(2, RoundingMode.HALF_UP);
    }

    private static boolean amountEquals(BigDecimal a, BigDecimal b) {
        return nz(a).compareTo(nz(b)) == 0;
    }
}
