package com.sqx.app.consulting.coupon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.consulting.common.enums.ConsultingBizError;
import com.sqx.app.consulting.common.enums.ConsultType;
import com.sqx.app.consulting.common.enums.CouponStatus;
import com.sqx.app.consulting.common.validator.ConsultingEnumValidator;
import com.sqx.app.consulting.coupon.db.service.ICouponTemplateService;
import com.sqx.app.consulting.coupon.db.service.ICouponUserService;
import com.sqx.app.consulting.coupon.domain.bo.CouponAvailableBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponMyPageBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponReceiveBo;
import com.sqx.app.consulting.coupon.domain.entity.CouponTemplate;
import com.sqx.app.consulting.coupon.domain.entity.CouponUser;
import com.sqx.app.consulting.coupon.domain.vo.CouponAvailableVo;
import com.sqx.app.consulting.coupon.domain.vo.CouponClaimableVo;
import com.sqx.app.consulting.coupon.domain.vo.CouponMyPageVo;
import com.sqx.app.consulting.coupon.domain.vo.CouponReceiveVo;
import com.sqx.app.consulting.coupon.domain.vo.CouponSelectVo;
import com.sqx.app.consulting.coupon.service.CouponBizService;
import com.sqx.app.consulting.notice.support.SystemNoticePublisher;
import com.sqx.app.vip.order.support.VipSupport;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 优惠券业务实现（§4.7）
 */
@Slf4j
@Service
public class CouponBizServiceImpl implements CouponBizService {

    private static final int TEMPLATE_ENABLED = 1;
    /** 适用全部咨询类型 */
    private static final int CONSULT_TYPE_ALL = 0;
    private static final int EXPIRE_BATCH_LIMIT = 500;

    @Resource
    private ICouponUserService iCouponUserService;
    @Resource
    private ICouponTemplateService iCouponTemplateService;
    @Resource
    private IUserService iUserService;
    @Resource
    private SystemNoticePublisher systemNoticePublisher;

    @Override
    public IPage<CouponMyPageVo> myPage(CouponMyPageBo bo, Long userId) {
        if (!ConsultingEnumValidator.isValidCouponStatus(bo.getStatus())) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        Page<CouponUser> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<CouponUser> wrapper = buildMyPageWrapper(userId, bo.getStatus());
        IPage<CouponUser> entityPage = iCouponUserService.page(page, wrapper);
        List<CouponMyPageVo> voList = entityPage.getRecords().stream()
                .map(entity -> toMyPageVo(entity, bo.getStatus()))
                .collect(Collectors.toList());
        return PageUtil.copyPage(entityPage, voList);
    }

    @Override
    public CouponAvailableVo available(CouponAvailableBo bo, Long userId) {
        validateAvailableParams(bo);
        List<CouponUser> coupons = iCouponUserService.list(new LambdaQueryWrapper<CouponUser>()
                .eq(CouponUser::getUserId, userId)
                .eq(CouponUser::getStatus, CouponStatus.UNUSED.getCode())
                .orderByDesc(CouponUser::getId));

        UserEntity user = iUserService.getById(userId);
        boolean activeUserVip = VipSupport.isActiveUserVip(user);

        CouponAvailableVo result = new CouponAvailableVo();
        LocalDateTime now = LocalDateTime.now();
        for (CouponUser coupon : coupons) {
            String reason = resolveUnavailableReason(coupon, bo.getConsultType(), bo.getOriginalAmount(),
                    now, activeUserVip);
            CouponSelectVo item = toSelectVo(coupon);
            if (reason == null) {
                result.getAvailable().add(item);
            } else {
                item.setReason(reason);
                result.getUnavailable().add(item);
            }
        }
        return result;
    }

    @Override
    public List<CouponClaimableVo> claimable(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        UserEntity user = iUserService.getById(userId);
        boolean activeUserVip = VipSupport.isActiveUserVip(user);

        List<CouponTemplate> templates = iCouponTemplateService.list(new LambdaQueryWrapper<CouponTemplate>()
                .eq(CouponTemplate::getStatus, TEMPLATE_ENABLED)
                .orderByDesc(CouponTemplate::getVipOnly)
                .orderByDesc(CouponTemplate::getId));
        if (templates == null || templates.isEmpty()) {
            return Collections.emptyList();
        }

        List<CouponClaimableVo> result = new ArrayList<>();
        for (CouponTemplate template : templates) {
            if (template.getStartTime() != null && now.isBefore(template.getStartTime())) {
                continue;
            }
            if (template.getEndTime() != null && now.isAfter(template.getEndTime())) {
                continue;
            }
            int remain = Math.max(0, safeInt(template.getTotalStock()) - safeInt(template.getReceivedCount()));
            long userReceived = iCouponUserService.count(new LambdaQueryWrapper<CouponUser>()
                    .eq(CouponUser::getUserId, userId)
                    .eq(CouponUser::getTemplateId, template.getId()));
            boolean vipOnly = isVipOnly(template.getVipOnly());

            CouponClaimableVo vo = new CouponClaimableVo();
            vo.setCouponTemplateId(template.getId());
            vo.setName(template.getName());
            vo.setAmount(template.getAmount());
            vo.setThresholdAmount(template.getThreshold());
            vo.setDescription(template.getDescription());
            vo.setUseRule(template.getUseRule());
            vo.setVipOnly(vipOnly ? 1 : 0);
            vo.setStartTime(template.getStartTime());
            vo.setEndTime(template.getEndTime());
            vo.setRemainStock(remain);

            if (remain <= 0) {
                vo.setClaimable(false);
                vo.setReason("已领完");
            } else if (userReceived >= safeInt(template.getPerUserLimit())) {
                vo.setClaimable(false);
                vo.setReason("已领取");
            } else if (vipOnly && !activeUserVip) {
                vo.setClaimable(false);
                vo.setReason("仅用户会员可领");
            } else {
                vo.setClaimable(true);
            }
            // 领券中心优先展示仍可领 + 会员专属（含未开通提示）
            if (Boolean.TRUE.equals(vo.getClaimable()) || vipOnly) {
                result.add(vo);
            }
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CouponReceiveVo receive(CouponReceiveBo bo, Long userId) {
        if (bo.getCouponTemplateId() == null) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        CouponTemplate template = iCouponTemplateService.getById(bo.getCouponTemplateId());
        if (template == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        validateTemplateReceivable(template, userId);

        CouponUser couponUser = buildCouponUserFromTemplate(template, userId);
        iCouponUserService.save(couponUser);

        template.setReceivedCount(safeInt(template.getReceivedCount()) + 1);
        iCouponTemplateService.updateById(template);
        systemNoticePublisher.notifyCouponReceived(userId, couponUser.getName(), couponUser.getId());

        CouponReceiveVo vo = new CouponReceiveVo();
        vo.setId(couponUser.getId());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markUsed(Long couponUserId, Long userId) {
        if (couponUserId == null) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        CouponUser coupon = requireOwnedCoupon(couponUserId, userId);
        if (!Objects.equals(coupon.getStatus(), CouponStatus.UNUSED.getCode())) {
            throw new BizException(ConsultingBizError.COUPON_UNAVAILABLE);
        }
        if (isExpired(coupon, LocalDateTime.now())) {
            coupon.setStatus(CouponStatus.EXPIRED.getCode());
            iCouponUserService.updateById(coupon);
            throw new BizException(ConsultingBizError.COUPON_UNAVAILABLE);
        }
        coupon.setStatus(CouponStatus.USED.getCode());
        coupon.setLockedOrderId(null);
        iCouponUserService.updateById(coupon);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void lockCoupon(Long couponUserId, Long userId, Long orderId) {
        CouponUser coupon = requireOwnedCoupon(couponUserId, userId);
        if (!Objects.equals(coupon.getStatus(), CouponStatus.UNUSED.getCode())) {
            throw new BizException(ConsultingBizError.COUPON_UNAVAILABLE);
        }
        if (coupon.getLockedOrderId() != null && !Objects.equals(coupon.getLockedOrderId(), orderId)) {
            throw new BizException(ConsultingBizError.COUPON_UNAVAILABLE);
        }
        if (isExpired(coupon, LocalDateTime.now())) {
            throw new BizException(ConsultingBizError.COUPON_UNAVAILABLE);
        }
        if (isVipOnly(coupon.getVipOnly()) && !VipSupport.isActiveUserVip(iUserService.getById(userId))) {
            throw new BizException(ConsultingBizError.COUPON_UNAVAILABLE);
        }
        coupon.setLockedOrderId(orderId);
        iCouponUserService.updateById(coupon);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlockCoupon(Long couponUserId, Long userId) {
        if (couponUserId == null) {
            return;
        }
        CouponUser coupon = requireOwnedCoupon(couponUserId, userId);
        if (Objects.equals(coupon.getStatus(), CouponStatus.UNUSED.getCode())) {
            coupon.setLockedOrderId(null);
            iCouponUserService.updateById(coupon);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreCoupon(Long couponUserId, Long userId) {
        if (couponUserId == null) {
            return;
        }
        CouponUser coupon = requireOwnedCoupon(couponUserId, userId);
        LocalDateTime now = LocalDateTime.now();
        if (Objects.equals(coupon.getStatus(), CouponStatus.UNUSED.getCode())) {
            coupon.setLockedOrderId(null);
            iCouponUserService.updateById(coupon);
            return;
        }
        if (!Objects.equals(coupon.getStatus(), CouponStatus.USED.getCode())) {
            return;
        }
        if (isExpired(coupon, now)) {
            coupon.setStatus(CouponStatus.EXPIRED.getCode());
        } else {
            coupon.setStatus(CouponStatus.UNUSED.getCode());
        }
        coupon.setLockedOrderId(null);
        iCouponUserService.updateById(coupon);
    }

    @Override
    public void validateCouponForOrder(Long couponUserId, Long userId, Integer consultType,
                                       BigDecimal originalAmount) {
        if (couponUserId == null) {
            return;
        }
        CouponUser coupon = requireOwnedCoupon(couponUserId, userId);
        LocalDateTime now = LocalDateTime.now();
        UserEntity user = iUserService.getById(userId);
        String reason = resolveUnavailableReason(coupon, consultType, originalAmount, now,
                VipSupport.isActiveUserVip(user));
        if (reason != null || coupon.getLockedOrderId() != null) {
            throw new BizException(ConsultingBizError.COUPON_UNAVAILABLE);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int closeExpiredCoupons() {
        LocalDateTime now = LocalDateTime.now();
        List<CouponUser> expired = iCouponUserService.list(new LambdaQueryWrapper<CouponUser>()
                .eq(CouponUser::getStatus, CouponStatus.UNUSED.getCode())
                .isNotNull(CouponUser::getExpireTime)
                .le(CouponUser::getExpireTime, now)
                .last("LIMIT " + EXPIRE_BATCH_LIMIT));
        if (expired.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (CouponUser coupon : expired) {
            boolean ok = iCouponUserService.update(null, new LambdaUpdateWrapper<CouponUser>()
                    .eq(CouponUser::getId, coupon.getId())
                    .eq(CouponUser::getStatus, CouponStatus.UNUSED.getCode())
                    .set(CouponUser::getStatus, CouponStatus.EXPIRED.getCode())
                    .set(CouponUser::getLockedOrderId, null));
            if (ok) {
                count++;
            }
        }
        if (count > 0) {
            log.info("优惠券到期扫描：已处理 {} 条", count);
        }
        return count;
    }

    private LambdaQueryWrapper<CouponUser> buildMyPageWrapper(Long userId, Integer tabStatus) {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<CouponUser> wrapper = new LambdaQueryWrapper<CouponUser>()
                .eq(CouponUser::getUserId, userId)
                .orderByDesc(CouponUser::getId);
        if (Objects.equals(tabStatus, CouponStatus.VOIDED.getCode())) {
            wrapper.eq(CouponUser::getStatus, CouponStatus.VOIDED.getCode());
            return wrapper;
        }
        wrapper.ne(CouponUser::getStatus, CouponStatus.VOIDED.getCode());
        if (Objects.equals(tabStatus, CouponStatus.UNUSED.getCode())) {
            wrapper.eq(CouponUser::getStatus, CouponStatus.UNUSED.getCode())
                    .and(w -> w.isNull(CouponUser::getExpireTime).or().gt(CouponUser::getExpireTime, now));
        } else if (Objects.equals(tabStatus, CouponStatus.USED.getCode())) {
            wrapper.eq(CouponUser::getStatus, CouponStatus.USED.getCode());
        } else if (Objects.equals(tabStatus, CouponStatus.EXPIRED.getCode())) {
            wrapper.and(w -> w.eq(CouponUser::getStatus, CouponStatus.EXPIRED.getCode())
                    .or(sub -> sub.eq(CouponUser::getStatus, CouponStatus.UNUSED.getCode())
                            .isNotNull(CouponUser::getExpireTime)
                            .le(CouponUser::getExpireTime, now)));
        }
        return wrapper;
    }

    private void validateAvailableParams(CouponAvailableBo bo) {
        if (bo.getPractitionerId() == null
                || !ConsultingEnumValidator.isValidConsultType(bo.getConsultType())
                || bo.getOriginalAmount() == null
                || bo.getOriginalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
    }

    private void validateTemplateReceivable(CouponTemplate template, Long userId) {
        LocalDateTime now = LocalDateTime.now();
        if (!Objects.equals(template.getStatus(), TEMPLATE_ENABLED)) {
            throw new BizException(ConsultingBizError.COUPON_UNAVAILABLE);
        }
        if (template.getStartTime() != null && now.isBefore(template.getStartTime())) {
            throw new BizException(ConsultingBizError.COUPON_UNAVAILABLE);
        }
        if (template.getEndTime() != null && now.isAfter(template.getEndTime())) {
            throw new BizException(ConsultingBizError.COUPON_UNAVAILABLE);
        }
        if (isVipOnly(template.getVipOnly()) && !VipSupport.isActiveUserVip(iUserService.getById(userId))) {
            throw new BizException("该优惠券仅用户会员可领取");
        }
        if (safeInt(template.getReceivedCount()) >= safeInt(template.getTotalStock())) {
            throw new BizException(ConsultingBizError.COUPON_UNAVAILABLE);
        }
        long userReceived = iCouponUserService.count(new LambdaQueryWrapper<CouponUser>()
                .eq(CouponUser::getUserId, userId)
                .eq(CouponUser::getTemplateId, template.getId()));
        if (userReceived >= safeInt(template.getPerUserLimit())) {
            throw new BizException(ConsultingBizError.COUPON_UNAVAILABLE);
        }
    }

    private CouponUser buildCouponUserFromTemplate(CouponTemplate template, Long userId) {
        CouponUser couponUser = new CouponUser();
        couponUser.setUserId(userId);
        couponUser.setTemplateId(template.getId());
        couponUser.setName(template.getName());
        couponUser.setStatus(CouponStatus.UNUSED.getCode());
        couponUser.setAmount(template.getAmount());
        couponUser.setThreshold(template.getThreshold());
        couponUser.setDescription(template.getDescription());
        couponUser.setUseRule(template.getUseRule());
        couponUser.setConsultType(safeInt(template.getConsultType()));
        couponUser.setVipOnly(isVipOnly(template.getVipOnly()) ? 1 : 0);
        couponUser.setStartTime(template.getStartTime());
        couponUser.setExpireTime(template.getEndTime());
        return couponUser;
    }

    private CouponUser requireOwnedCoupon(Long couponUserId, Long userId) {
        CouponUser coupon = iCouponUserService.getById(couponUserId);
        if (coupon == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (!Objects.equals(coupon.getUserId(), userId)) {
            throw new BizException(ConsultingBizError.COUPON_UNAVAILABLE);
        }
        return coupon;
    }

    private String resolveUnavailableReason(CouponUser coupon, Integer consultType,
                                            BigDecimal originalAmount, LocalDateTime now,
                                            boolean activeUserVip) {
        if (isExpired(coupon, now)) {
            return "已过期";
        }
        if (coupon.getStartTime() != null && now.isBefore(coupon.getStartTime())) {
            return "未到生效时间";
        }
        if (isVipOnly(coupon.getVipOnly()) && !activeUserVip) {
            return "仅用户会员可用";
        }
        if (!matchesConsultType(coupon.getConsultType(), consultType)) {
            return "不适用于当前咨询类型";
        }
        BigDecimal threshold = coupon.getThreshold() == null ? BigDecimal.ZERO : coupon.getThreshold();
        if (originalAmount.compareTo(threshold) < 0) {
            return "未满使用门槛";
        }
        return null;
    }

    private boolean isVipOnly(Integer vipOnly) {
        return Objects.equals(vipOnly, 1);
    }

    private boolean matchesConsultType(Integer couponConsultType, Integer orderConsultType) {
        if (couponConsultType == null || couponConsultType == CONSULT_TYPE_ALL) {
            return true;
        }
        return Objects.equals(couponConsultType, orderConsultType);
    }

    private boolean isExpired(CouponUser coupon, LocalDateTime now) {
        return coupon.getExpireTime() != null && !coupon.getExpireTime().isAfter(now);
    }

    private CouponMyPageVo toMyPageVo(CouponUser entity, Integer tabStatus) {
        CouponMyPageVo vo = new CouponMyPageVo();
        vo.setId(entity.getId());
        vo.setName(entity.getName());
        vo.setAmount(entity.getAmount());
        vo.setThresholdAmount(entity.getThreshold());
        vo.setStartTime(entity.getStartTime());
        vo.setEndTime(entity.getExpireTime());
        vo.setDescription(entity.getDescription());
        vo.setUseRule(entity.getUseRule());
        vo.setVipOnly(safeInt(entity.getVipOnly()));
        if (Objects.equals(tabStatus, CouponStatus.EXPIRED.getCode())
                && Objects.equals(entity.getStatus(), CouponStatus.UNUSED.getCode())
                && isExpired(entity, LocalDateTime.now())) {
            vo.setStatus(CouponStatus.EXPIRED.getCode());
        } else {
            vo.setStatus(entity.getStatus());
        }
        return vo;
    }

    private CouponSelectVo toSelectVo(CouponUser entity) {
        CouponSelectVo vo = new CouponSelectVo();
        vo.setId(entity.getId());
        vo.setName(entity.getName());
        vo.setAmount(entity.getAmount());
        vo.setThresholdAmount(entity.getThreshold());
        vo.setStartTime(entity.getStartTime());
        vo.setEndTime(entity.getExpireTime());
        vo.setDescription(entity.getDescription());
        vo.setUseRule(entity.getUseRule());
        vo.setVipOnly(safeInt(entity.getVipOnly()));
        return vo;
    }

    private int safeInt(Integer value) {
        return value == null ? 0 : value;
    }
}
