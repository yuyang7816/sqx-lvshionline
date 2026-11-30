package com.sqx.app.consulting.indent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.pay.refund.ChannelRefundService;
import com.sqx.app.base.pay.support.PayChannelSupport;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.consulting.common.enums.OrderStatus;
import com.sqx.app.consulting.common.state.OrderStatusTransition;
import com.sqx.app.consulting.consultingProfile.db.service.IConsultingProfileService;
import com.sqx.app.consulting.consultingProfile.domain.entity.ConsultingProfile;
import com.sqx.app.consulting.indent.db.service.IIndentService;
import com.sqx.app.consulting.indent.domain.bo.IndentAdminForceActionBo;
import com.sqx.app.consulting.indent.domain.bo.IndentAdminInfoBo;
import com.sqx.app.consulting.indent.domain.bo.IndentAdminPageBo;
import com.sqx.app.consulting.indent.domain.bo.IndentAdminRemarkBo;
import com.sqx.app.consulting.indent.domain.bo.IndentAdminSettleBo;
import com.sqx.app.consulting.indent.domain.bo.IndentRefundAuditBo;
import com.sqx.app.consulting.indent.domain.bo.IndentRefundInfoBo;
import com.sqx.app.consulting.indent.domain.bo.IndentRefundPageBo;
import com.sqx.app.consulting.indent.domain.entity.Indent;
import com.sqx.app.consulting.indent.domain.vo.IndentAdminVo;
import com.sqx.app.consulting.indent.domain.vo.IndentRefundAuditVo;
import com.sqx.app.consulting.indent.service.IndentAdminService;
import com.sqx.app.consulting.indent.support.IndentOrderSupport;
import com.sqx.app.consulting.coupon.service.CouponBizService;
import com.sqx.app.consulting.notice.support.SystemNoticePublisher;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import com.sqx.app.referral.commission.service.ReferralSettleService;
import com.sqx.app.wallet.constants.WalletConstant;
import com.sqx.app.wallet.settlement.service.WalletSettlementService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 管理端订单服务实现
 */
@Service
public class IndentAdminServiceImpl implements IndentAdminService {

    private static final List<Integer> REFUND_STATUSES = Arrays.asList(
            OrderStatus.REFUNDING.getCode(),
            OrderStatus.REFUNDED.getCode());

    @Resource
    private IIndentService iIndentService;
    @Resource
    private IUserService iUserService;
    @Resource
    private IPractitionerService iPractitionerService;
    @Resource
    private IConsultingProfileService iConsultingProfileService;
    @Resource
    private ChannelRefundService channelRefundService;
    @Resource
    private SystemNoticePublisher systemNoticePublisher;
    @Resource
    private CouponBizService couponBizService;
    @Resource
    private WalletSettlementService walletSettlementService;
    @Resource
    private ReferralSettleService referralSettleService;

    @Override
    public IPage<IndentRefundAuditVo> refundPage(IndentRefundPageBo bo) {
        Page<Indent> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<Indent> wrapper = new LambdaQueryWrapper<>();
        if (bo.getOrderStatus() != null) {
            wrapper.eq(Indent::getOrderStatus, bo.getOrderStatus());
        } else {
            wrapper.in(Indent::getOrderStatus, REFUND_STATUSES);
        }
        if (StringUtils.isNotBlank(bo.getOrderNo())) {
            wrapper.like(Indent::getOrderNo, bo.getOrderNo().trim());
        }
        applyKeywordFilter(wrapper, bo.getKeyword());
        wrapper.orderByDesc(Indent::getUpdateTime);

        IPage<Indent> entityPage = iIndentService.page(page, wrapper);
        List<IndentRefundAuditVo> voList = assembleRefundVoList(entityPage.getRecords());
        return PageUtil.copyPage(entityPage, voList);
    }

    @Override
    public IndentRefundAuditVo refundInfo(IndentRefundInfoBo bo) {
        Indent indent = requireRefundIndent(bo.getId());
        List<IndentRefundAuditVo> voList = assembleRefundVoList(Collections.singletonList(indent));
        return voList.isEmpty() ? null : voList.get(0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refundAudit(IndentRefundAuditBo bo) {
        Indent indent = requireRefundingIndent(bo.getId());
        Indent update = new Indent();
        update.setId(indent.getId());
        if (Boolean.TRUE.equals(bo.getPass())) {
            if (!OrderStatusTransition.canTransit(OrderStatus.REFUNDING, OrderStatus.REFUNDED)) {
                throw new BizException("当前状态不可审核通过");
            }
            update.setOrderStatus(OrderStatus.REFUNDED.getCode());
            update.setRefundRejectReason(null);
            channelRefundService.refundIndent(indent);
            update.setRefundNo(indent.getRefundNo());
            update.setRefundTradeNo(indent.getRefundTradeNo());
            update.setRefundTime(indent.getRefundTime());
            update.setPayChannel(indent.getPayChannel());
        } else {
            if (StringUtils.isBlank(bo.getRejectReason())) {
                throw new BizException("拒绝原因不能为空");
            }
            Integer revertStatus = indent.getRefundFromStatus();
            if (revertStatus == null) {
                revertStatus = OrderStatus.PENDING_CONSULT.getCode();
            }
            update.setOrderStatus(revertStatus);
            update.setRefundRejectReason(bo.getRejectReason().trim());
        }
        iIndentService.updateById(update);
        if (Boolean.TRUE.equals(bo.getPass())) {
            indent.setOrderStatus(OrderStatus.REFUNDED.getCode());
            if (indent.getCouponId() != null) {
                couponBizService.restoreCoupon(indent.getCouponId(), indent.getUserId());
            }
            systemNoticePublisher.notifyRefundSuccess(indent);
        } else {
            systemNoticePublisher.notifyRefundFailed(indent, bo.getRejectReason());
        }
    }

    @Override
    public IPage<IndentAdminVo> page(IndentAdminPageBo bo) {
        Page<Indent> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<Indent> wrapper = buildAdminQueryWrapper(bo);
        wrapper.orderByDesc(Indent::getCreateTime);

        IPage<Indent> entityPage = iIndentService.page(page, wrapper);
        List<IndentAdminVo> voList = assembleAdminVoList(entityPage.getRecords());
        return PageUtil.copyPage(entityPage, voList);
    }

    @Override
    public IndentAdminVo info(IndentAdminInfoBo bo) {
        Indent indent = requireIndent(bo.getId());
        List<IndentAdminVo> voList = assembleAdminVoList(Collections.singletonList(indent));
        return voList.isEmpty() ? null : voList.get(0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRemark(IndentAdminRemarkBo bo) {
        requireIndent(bo.getId());
        Indent update = new Indent();
        update.setId(bo.getId());
        update.setAdminRemark(StringUtils.trimToNull(bo.getAdminRemark()));
        iIndentService.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void forceAction(IndentAdminForceActionBo bo) {
        Indent indent = requireIndent(bo.getId());
        String action = bo.getAction().trim().toLowerCase();
        Indent update = new Indent();
        update.setId(indent.getId());
        if (StringUtils.isNotBlank(bo.getRemark())) {
            update.setAdminRemark(bo.getRemark().trim());
        }
        if ("cancel".equals(action)) {
            Integer status = indent.getOrderStatus();
            if (!Objects.equals(status, OrderStatus.UNPAID.getCode())
                    && !Objects.equals(status, OrderStatus.PENDING_CONSULT.getCode())) {
                throw new BizException("仅待付款或待咨询订单可强制取消");
            }
            if (Objects.equals(status, OrderStatus.PENDING_CONSULT.getCode())) {
                channelRefundService.refundIndent(indent);
                update.setOrderStatus(OrderStatus.REFUNDED.getCode());
                update.setRefundNo(indent.getRefundNo());
                update.setRefundTradeNo(indent.getRefundTradeNo());
                update.setRefundTime(indent.getRefundTime());
                update.setPayChannel(indent.getPayChannel());
                if (StringUtils.isBlank(update.getAdminRemark())) {
                    update.setAdminRemark("管理端强制取消并原路退款");
                }
            } else {
                update.setOrderStatus(OrderStatus.CANCELLED.getCode());
            }
            iIndentService.updateById(update);
            if (indent.getCouponId() != null) {
                couponBizService.restoreCoupon(indent.getCouponId(), indent.getUserId());
            }
            if (Objects.equals(update.getOrderStatus(), OrderStatus.REFUNDED.getCode())) {
                indent.setOrderStatus(OrderStatus.REFUNDED.getCode());
                systemNoticePublisher.notifyRefundSuccess(indent);
                systemNoticePublisher.notifyOrderCancel(indent, "管理端强制取消并退款");
            } else {
                indent.setOrderStatus(OrderStatus.CANCELLED.getCode());
                systemNoticePublisher.notifyOrderCancel(indent, "管理端强制取消");
            }
            return;
        } else if ("finish".equals(action)) {
            if (!Objects.equals(indent.getOrderStatus(), OrderStatus.CONSULTING.getCode())) {
                throw new BizException("仅咨询中订单可强制结束");
            }
            update.setOrderStatus(OrderStatus.PENDING_EVALUATE.getCode());
            iIndentService.updateById(update);
            if (indent.getPractitionerId() != null) {
                iPractitionerService.update(
                        null,
                        new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Practitioner>()
                                .eq(Practitioner::getId, indent.getPractitionerId())
                                .setSql("service_count = IFNULL(service_count, 0) + 1"));
            }
            return;
        } else {
            throw new BizException("不支持的操作类型");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void retrySettle(IndentAdminSettleBo bo) {
        Indent indent = requireIndent(bo.getId());
        if (!Objects.equals(indent.getOrderStatus(), OrderStatus.COMPLETED.getCode())) {
            throw new BizException("仅已完成订单可补结算");
        }
        if (Objects.equals(indent.getSettlementStatus(), WalletConstant.SETTLEMENT_DONE)) {
            throw new BizException("订单已结算，无需重复操作");
        }
        walletSettlementService.settleAfterEvaluate(indent);
        referralSettleService.settleIndent(indent.getUserId(), indent.getId(), indent.getPayAmount(), indent.getOrderNo());
        Indent latest = iIndentService.getById(indent.getId());
        if (latest == null || !Objects.equals(latest.getSettlementStatus(), WalletConstant.SETTLEMENT_DONE)) {
            throw new BizException("补结算未完成：请确认律师账号是否存在");
        }
    }

    private LambdaQueryWrapper<Indent> buildAdminQueryWrapper(IndentAdminPageBo bo) {
        LambdaQueryWrapper<Indent> wrapper = new LambdaQueryWrapper<>();
        if (bo.getOrderStatus() != null) {
            wrapper.eq(Indent::getOrderStatus, bo.getOrderStatus());
        }
        if (bo.getConsultType() != null) {
            wrapper.eq(Indent::getConsultType, bo.getConsultType());
        }
        if (bo.getPractitionerId() != null) {
            wrapper.eq(Indent::getPractitionerId, bo.getPractitionerId());
        }
        if (bo.getUserId() != null) {
            wrapper.eq(Indent::getUserId, bo.getUserId());
        }
        if (bo.getSettlementStatus() != null) {
            wrapper.eq(Indent::getSettlementStatus, bo.getSettlementStatus());
        }
        if (StringUtils.isNotBlank(bo.getOrderNo())) {
            wrapper.like(Indent::getOrderNo, bo.getOrderNo().trim());
        }
        applyKeywordFilter(wrapper, bo.getKeyword());
        return wrapper;
    }

    private void applyKeywordFilter(LambdaQueryWrapper<Indent> wrapper, String keyword) {
        if (StringUtils.isBlank(keyword)) {
            return;
        }
        String trimmed = keyword.trim();
        List<Long> userIds = iUserService.list(new LambdaQueryWrapper<UserEntity>()
                        .like(UserEntity::getPhone, trimmed))
                .stream()
                .map(UserEntity::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        wrapper.and(w -> {
            w.like(Indent::getOrderNo, trimmed);
            if (CollectionUtils.isNotEmpty(userIds)) {
                w.or().in(Indent::getUserId, userIds);
            }
        });
    }

    private List<IndentRefundAuditVo> assembleRefundVoList(List<Indent> indents) {
        if (CollectionUtils.isEmpty(indents)) {
            return Collections.emptyList();
        }
        Map<Long, UserEntity> userMap = loadUserMap(indents);
        Map<Long, Practitioner> practitionerMap = loadPractitionerMap(indents);
        Map<Long, ConsultingProfile> profileMap = loadProfileMap(indents);
        List<IndentRefundAuditVo> result = new ArrayList<>(indents.size());
        for (Indent indent : indents) {
            result.add(toRefundVo(indent, userMap.get(indent.getUserId()),
                    practitionerMap.get(indent.getPractitionerId()),
                    profileMap.get(indent.getProfileId())));
        }
        return result;
    }

    private List<IndentAdminVo> assembleAdminVoList(List<Indent> indents) {
        if (CollectionUtils.isEmpty(indents)) {
            return Collections.emptyList();
        }
        Map<Long, UserEntity> userMap = loadUserMap(indents);
        Map<Long, Practitioner> practitionerMap = loadPractitionerMap(indents);
        Map<Long, ConsultingProfile> profileMap = loadProfileMap(indents);
        List<IndentAdminVo> result = new ArrayList<>(indents.size());
        for (Indent indent : indents) {
            result.add(toAdminVo(indent, userMap.get(indent.getUserId()),
                    practitionerMap.get(indent.getPractitionerId()),
                    profileMap.get(indent.getProfileId())));
        }
        return result;
    }

    private IndentRefundAuditVo toRefundVo(Indent indent, UserEntity user, Practitioner practitioner,
                                           ConsultingProfile profile) {
        IndentRefundAuditVo vo = new IndentRefundAuditVo();
        vo.setOrderId(indent.getId());
        vo.setOrderNo(indent.getOrderNo());
        vo.setOrderStatus(indent.getOrderStatus());
        vo.setOrderStatusText(IndentOrderSupport.orderStatusText(indent.getOrderStatus()));
        vo.setUserId(indent.getUserId());
        vo.setConsultType(indent.getConsultType());
        vo.setConsultTypeText(IndentOrderSupport.consultTypeText(indent.getConsultType()));
        vo.setPayAmount(indent.getPayAmount());
        vo.setPayChannel(indent.getPayChannel());
        vo.setPayChannelText(PayChannelSupport.channelText(indent.getPayChannel()));
        vo.setPayTradeNo(indent.getPayTradeNo());
        vo.setRefundNo(indent.getRefundNo());
        vo.setRefundTradeNo(indent.getRefundTradeNo());
        vo.setRefundTime(indent.getRefundTime());
        vo.setDescription(indent.getDescription());
        vo.setRefundReason(indent.getRefundReason());
        vo.setRefundRejectReason(indent.getRefundRejectReason());
        vo.setAppointTime(indent.getAppointTime());
        vo.setCreateTime(indent.getCreateTime());
        vo.setUpdateTime(indent.getUpdateTime());
        if (user != null) {
            vo.setUserPhone(user.getPhone());
            vo.setUserName(StringUtils.defaultIfBlank(user.getUserName(), user.getPhone()));
        }
        if (practitioner != null) {
            vo.setPractitionerId(practitioner.getId());
            vo.setPractitionerName(practitioner.getName());
        }
        if (profile != null) {
            vo.setPatientName(profile.getName());
        }
        return vo;
    }

    private IndentAdminVo toAdminVo(Indent indent, UserEntity user, Practitioner practitioner,
                                    ConsultingProfile profile) {
        IndentAdminVo vo = new IndentAdminVo();
        vo.setOrderId(indent.getId());
        vo.setOrderNo(indent.getOrderNo());
        vo.setOrderStatus(indent.getOrderStatus());
        vo.setOrderStatusText(IndentOrderSupport.orderStatusText(indent.getOrderStatus()));
        vo.setUserId(indent.getUserId());
        vo.setConsultType(indent.getConsultType());
        vo.setConsultTypeText(IndentOrderSupport.consultTypeText(indent.getConsultType()));
        vo.setProfileId(indent.getProfileId());
        vo.setSessionId(indent.getSessionId());
        vo.setOriginalAmount(indent.getOriginalAmount());
        vo.setPayAmount(indent.getPayAmount());
        vo.setPlatformCommission(indent.getPlatformCommission());
        vo.setPractitionerIncome(indent.getPractitionerIncome());
        vo.setFirstCommission(indent.getFirstCommission());
        vo.setSecondCommission(indent.getSecondCommission());
        vo.setSettlementStatus(indent.getSettlementStatus());
        vo.setSettlementStatusText(Objects.equals(indent.getSettlementStatus(), WalletConstant.SETTLEMENT_DONE)
                ? "已结算" : "未结算");
        vo.setPayChannel(indent.getPayChannel());
        vo.setPayChannelText(PayChannelSupport.channelText(indent.getPayChannel()));
        vo.setPayTradeNo(indent.getPayTradeNo());
        vo.setPayTime(indent.getPayTime());
        vo.setCouponAmount(indent.getCouponAmount());
        vo.setVipDiscountAmount(indent.getVipDiscountAmount());
        vo.setDescription(indent.getDescription());
        vo.setImagesJson(indent.getImagesJson());
        vo.setRefundReason(indent.getRefundReason());
        vo.setRefundRejectReason(indent.getRefundRejectReason());
        vo.setRefundNo(indent.getRefundNo());
        vo.setRefundTradeNo(indent.getRefundTradeNo());
        vo.setRefundTime(indent.getRefundTime());
        vo.setAdminRemark(indent.getAdminRemark());
        vo.setAppointTime(indent.getAppointTime());
        vo.setCreateTime(indent.getCreateTime());
        vo.setUpdateTime(indent.getUpdateTime());
        if (user != null) {
            vo.setUserPhone(user.getPhone());
            vo.setUserName(StringUtils.defaultIfBlank(user.getUserName(), user.getPhone()));
        }
        if (practitioner != null) {
            vo.setPractitionerId(practitioner.getId());
            vo.setPractitionerName(practitioner.getName());
            vo.setPractitionerPhone(practitioner.getPhone());
        }
        if (profile != null) {
            vo.setPatientName(profile.getName());
        }
        return vo;
    }

    private Map<Long, UserEntity> loadUserMap(List<Indent> indents) {
        List<Long> userIds = indents.stream().map(Indent::getUserId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return iUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u, (a, b) -> a));
    }

    private Map<Long, Practitioner> loadPractitionerMap(List<Indent> indents) {
        List<Long> practitionerIds = indents.stream().map(Indent::getPractitionerId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (practitionerIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return iPractitionerService.listByIds(practitionerIds).stream()
                .collect(Collectors.toMap(Practitioner::getId, p -> p, (a, b) -> a));
    }

    private Map<Long, ConsultingProfile> loadProfileMap(List<Indent> indents) {
        List<Long> profileIds = indents.stream().map(Indent::getProfileId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (profileIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return iConsultingProfileService.listByIds(profileIds).stream()
                .collect(Collectors.toMap(ConsultingProfile::getId, p -> p, (a, b) -> a));
    }

    private Indent requireIndent(Long orderId) {
        Indent indent = iIndentService.getById(orderId);
        if (indent == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return indent;
    }

    private Indent requireRefundIndent(Long orderId) {
        Indent indent = iIndentService.getById(orderId);
        if (indent == null || !REFUND_STATUSES.contains(indent.getOrderStatus())) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return indent;
    }

    private Indent requireRefundingIndent(Long orderId) {
        Indent indent = iIndentService.getById(orderId);
        if (indent == null || !Objects.equals(indent.getOrderStatus(), OrderStatus.REFUNDING.getCode())) {
            throw new BizException("当前订单不可退款审核");
        }
        return indent;
    }
}
