package com.sqx.app.consulting.indent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.support.BizTimeoutConfigSupport;
import com.sqx.app.base.pay.domain.BusinessParam;
import com.sqx.app.base.pay.enums.BusinessType;
import com.sqx.app.base.pay.record.PayRecordConstant;
import com.sqx.app.base.pay.record.service.PayRecordService;
import com.sqx.app.base.pay.refund.ChannelRefundService;
import com.sqx.app.base.pay.support.PayChannelSupport;
import com.sqx.app.wallet.constants.WalletConstant;
import com.sqx.app.wallet.pay.WalletBalancePayService;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.consulting.appointment.db.service.IScheduleSlotService;
import com.sqx.app.consulting.appointment.domain.entity.ScheduleSlot;
import com.sqx.app.consulting.appointment.service.ScheduleBizService;
import com.sqx.app.consulting.appointment.support.ScheduleSlotGenerator;
import com.sqx.app.consulting.chat.db.service.IChatSessionService;
import com.sqx.app.consulting.chat.domain.entity.ChatSession;
import com.sqx.app.consulting.common.enums.AuditStatus;
import com.sqx.app.consulting.common.enums.ConsultType;
import com.sqx.app.consulting.common.enums.ConsultingBizError;
import com.sqx.app.consulting.common.enums.OrderStatus;
import com.sqx.app.consulting.common.state.OrderStatusTransition;
import com.sqx.app.consulting.common.validator.ConsultingEnumValidator;
import com.sqx.app.consulting.consultingProfile.db.service.IConsultingProfileService;
import com.sqx.app.consulting.consultingProfile.domain.entity.ConsultingProfile;
import com.sqx.app.consulting.coupon.db.service.ICouponUserService;
import com.sqx.app.consulting.coupon.domain.entity.CouponUser;
import com.sqx.app.consulting.coupon.service.CouponBizService;
import com.sqx.app.consulting.evaluate.db.service.IEvaluateService;
import com.sqx.app.consulting.evaluate.domain.entity.Evaluate;
import com.sqx.app.consulting.follow.db.service.IUserFollowService;
import com.sqx.app.consulting.follow.domain.entity.UserFollow;
import com.sqx.app.consulting.indent.db.service.IIndentService;
import com.sqx.app.consulting.indent.domain.bo.IndentCancelBo;
import com.sqx.app.consulting.indent.domain.bo.IndentCreateBo;
import com.sqx.app.consulting.indent.domain.bo.IndentMyConsultingPageBo;
import com.sqx.app.consulting.indent.domain.bo.IndentOrderActionBo;
import com.sqx.app.consulting.indent.domain.bo.IndentPayBo;
import com.sqx.app.consulting.indent.domain.bo.IndentPreviewBo;
import com.sqx.app.consulting.indent.domain.bo.IndentPractitionerPageBo;
import com.sqx.app.consulting.indent.domain.bo.IndentRefundApplyBo;
import com.sqx.app.consulting.indent.domain.bo.IndentUserPageBo;
import com.sqx.app.consulting.indent.domain.entity.Indent;
import com.sqx.app.consulting.indent.domain.vo.IndentCardVo;
import com.sqx.app.consulting.indent.domain.vo.IndentCreateVo;
import com.sqx.app.consulting.indent.domain.vo.IndentEvaluateBriefVo;
import com.sqx.app.consulting.indent.domain.vo.IndentInfoVo;
import com.sqx.app.consulting.indent.domain.vo.IndentPayResultVo;
import com.sqx.app.consulting.indent.domain.vo.IndentPractitionerCardVo;
import com.sqx.app.consulting.indent.domain.vo.IndentPreviewVo;
import com.sqx.app.consulting.indent.domain.vo.IndentStartVo;
import com.sqx.app.consulting.indent.service.IndentBizService;
import com.sqx.app.consulting.chat.support.ChatSupport;
import com.sqx.app.consulting.indent.support.IndentOrderSupport;
import com.sqx.app.consulting.indent.support.IndentPricingHelper;
import com.sqx.app.consulting.notice.support.SystemNoticePublisher;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import com.sqx.app.referral.commission.domain.ReferralCommissionSplit;
import com.sqx.app.referral.commission.service.ReferralSettleService;
import com.sqx.app.vip.common.enums.VipTargetRole;
import com.sqx.app.vip.order.db.service.IVipOrderService;
import com.sqx.app.vip.order.domain.entity.VipOrder;
import com.sqx.app.vip.order.domain.enums.VipOrderStatus;
import com.sqx.app.vip.order.support.VipSupport;
import com.sqx.app.vip.plan.db.service.IVipPlanService;
import com.sqx.app.vip.plan.domain.entity.VipPlan;
import com.sqx.common.core.enums.SystemErrorCode;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.mybatis.utils.PageUtil;
import com.sqx.common.pay.domain.UnifiedPayRequest;
import com.sqx.common.pay.enums.PayChannel;
import com.sqx.common.pay.enums.PayTradeType;
import com.sqx.common.pay.service.IPayService;
import com.sqx.common.pay.channel.wechat.WechatPay;
import com.sqx.system.db.service.ISysConfigService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 订单业务实现（§4.9 计价/建单/支付/回调/查单）
 */
@Slf4j
@Service
public class IndentBizServiceImpl implements IndentBizService {

    private static final int MAX_IMAGE_COUNT = 9;
    @Resource
    private IIndentService iIndentService;
    @Resource
    private IPractitionerService iPractitionerService;
    @Resource
    private IUserService iUserService;
    @Resource
    private IConsultingProfileService iConsultingProfileService;
    @Resource
    private ICouponUserService iCouponUserService;
    @Resource
    private CouponBizService couponBizService;
    @Resource
    private IScheduleSlotService iScheduleSlotService;
    @Resource
    private ScheduleBizService scheduleBizService;
    @Resource
    private IChatSessionService iChatSessionService;
    @Resource
    private IUserFollowService iUserFollowService;
    @Resource
    private IEvaluateService iEvaluateService;
    @Resource
    private IPayService iPayService;
    @Resource
    private WechatPay wechatPay;
    @Resource
    private WalletBalancePayService walletBalancePayService;
    @Resource
    private PayRecordService payRecordService;
    @Resource
    private ObjectMapper objectMapper;
    @Resource
    private SystemNoticePublisher systemNoticePublisher;
    @Resource
    private ChannelRefundService channelRefundService;
    @Resource
    private IVipOrderService iVipOrderService;
    @Resource
    private IVipPlanService iVipPlanService;
    @Resource
    private ReferralSettleService referralSettleService;
    @Resource
    private ISysConfigService iSysConfigService;

    @Override
    public IndentPreviewVo preview(IndentPreviewBo bo, Long userId) {
        validatePreviewParams(bo);
        Practitioner practitioner = requireApprovedPractitioner(bo.getPractitionerId());

        IndentPreviewVo vo = buildBasePreview(practitioner, bo.getConsultType(), userId);
        if (Boolean.FALSE.equals(vo.getCanOrder())) {
            return vo;
        }

        CouponUser coupon = loadCouponIfPresent(bo.getCouponId(), userId);
        BigDecimal originalAmount = IndentPricingHelper.resolveOriginalAmount(practitioner, bo.getConsultType());
        if (originalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            vo.setCanOrder(false);
            vo.setForbidReason("律师未设置价格");
            return vo;
        }

        boolean isVip = isActiveVip(userId);
        IndentPreviewVo pricing = IndentPricingHelper.calculate(
                originalAmount, isVip, coupon, resolveVipDiscountRate(userId, bo.getConsultType()));
        vo.setOriginalAmount(pricing.getOriginalAmount());
        vo.setVipDiscountAmount(pricing.getVipDiscountAmount());
        vo.setCouponAmount(pricing.getCouponAmount());
        vo.setPayAmount(pricing.getPayAmount());
        vo.setIsVip(isVip);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public IndentCreateVo create(IndentCreateBo bo, Long userId) {
        validateCreateParams(bo);

        if (StringUtils.isNotBlank(bo.getClientRequestId())) {
            Indent existing = iIndentService.getOne(new LambdaQueryWrapper<Indent>()
                    .eq(Indent::getClientRequestId, bo.getClientRequestId())
                    .eq(Indent::getUserId, userId)
                    .last("LIMIT 1"));
            if (existing != null) {
                return toCreateVo(existing);
            }
        }

        Practitioner practitioner = requireApprovedPractitioner(bo.getPractitionerId());
        assertNotBookSelf(practitioner, userId);
        requireOwnedProfile(bo.getProfileId(), userId);

        BigDecimal originalAmount = IndentPricingHelper.resolveOriginalAmount(practitioner, bo.getConsultType());
        if (originalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }

        boolean isVip = isActiveVip(userId);
        CouponUser coupon = loadCouponIfPresent(bo.getCouponId(), userId);
        if (bo.getCouponId() != null) {
            couponBizService.validateCouponForOrder(bo.getCouponId(), userId, bo.getConsultType(), originalAmount);
        }
        IndentPreviewVo pricing = IndentPricingHelper.calculate(
                originalAmount, isVip, coupon, resolveVipDiscountRate(userId, bo.getConsultType()));

        LocalDateTime appointTime = null;
        if (Objects.equals(bo.getConsultType(), ConsultType.PHONE.getCode()) && bo.getAppointTime() != null) {
            appointTime = ScheduleSlotGenerator.normalizeSlotStart(bo.getAppointTime());
            assertSlotAvailable(practitioner.getId(), appointTime);
        }

        Indent indent = new Indent();
        indent.setOrderNo(GenUtil.genOrderNo());
        indent.setClientRequestId(StringUtils.trimToNull(bo.getClientRequestId()));
        indent.setUserId(userId);
        indent.setPractitionerId(practitioner.getId());
        indent.setConsultType(bo.getConsultType());
        indent.setProfileId(bo.getProfileId());
        indent.setDescription(bo.getDescription());
        indent.setImagesJson(toImagesJson(bo.getImageUrls()));
        indent.setAppointTime(appointTime);
        indent.setOriginalAmount(pricing.getOriginalAmount());
        indent.setVipDiscountAmount(pricing.getVipDiscountAmount());
        indent.setCouponAmount(pricing.getCouponAmount());
        indent.setPayAmount(pricing.getPayAmount());
        indent.setCouponId(bo.getCouponId());
        indent.setOrderStatus(OrderStatus.UNPAID.getCode());
        indent.setExpireTime(LocalDateTime.now().plusMinutes(
                BizTimeoutConfigSupport.indentPayExpireMinutes(iSysConfigService)));
        ReferralCommissionSplit commissionSplit = referralSettleService.computeIndentSplit(userId, pricing.getPayAmount());
        indent.setPlatformCommission(nzAmount(commissionSplit.getPlatformAmount()));
        indent.setPractitionerIncome(nzAmount(commissionSplit.getPractitionerIncome()));
        indent.setFirstCommission(nzAmount(commissionSplit.getFirstAmount()));
        indent.setSecondCommission(nzAmount(commissionSplit.getSecondAmount()));
        iIndentService.save(indent);

        if (bo.getCouponId() != null) {
            couponBizService.lockCoupon(bo.getCouponId(), userId, indent.getId());
        }
        if (appointTime != null) {
            lockScheduleSlot(practitioner.getId(), appointTime, indent.getId());
        }

        return toCreateVo(indent);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String pay(IndentPayBo bo, Long userId) {
        if (bo.getOrderId() == null || StringUtils.isBlank(bo.getChannel())) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        PayChannelSupport.rejectMock(bo.getChannel());
        PayChannel payChannel = PayChannel.fromCode(bo.getChannel());
        boolean walletPay = PayChannelSupport.isWallet(bo.getChannel());
        if (!walletPay && StringUtils.isBlank(bo.getTradeType())) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        if (!walletPay && StringUtils.isBlank(bo.getRedirectUri())
                && !Objects.equals(bo.getTradeType(), PayTradeType.JSAPI.getCode())
                && !Objects.equals(bo.getTradeType(), PayTradeType.APP.getCode())) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        if (Objects.equals(payChannel, PayChannel.WX)
                && Objects.equals(bo.getTradeType(), PayTradeType.JSAPI.getCode())
                && StringUtils.isBlank(bo.getOpenId())) {
            throw new BizException("微信支付缺少 openId");
        }

        Indent indent = requireOwnedIndent(bo.getOrderId(), userId);
        if (!Objects.equals(indent.getOrderStatus(), OrderStatus.UNPAID.getCode())) {
            throw new BizException(ConsultingBizError.ORDER_STATUS_NOT_ALLOWED);
        }
        if (indent.getExpireTime() != null && LocalDateTime.now().isAfter(indent.getExpireTime())) {
            throw new BizException(ConsultingBizError.ORDER_STATUS_NOT_ALLOWED);
        }

        indent.setPayChannel(payChannel.getValue());
        indent.setPayTradeType(walletPay ? PayChannel.WALLET.getValue() : bo.getTradeType());
        iIndentService.updateById(indent);
        payRecordService.createOrUpdatePendingPay(userId, PayRecordConstant.BIZ_INDENT, indent.getId(),
                indent.getOrderNo(), payChannel.getValue(), indent.getPayTradeType(), indent.getPayAmount());

        BigDecimal payAmount = indent.getPayAmount() == null ? BigDecimal.ZERO : indent.getPayAmount();
        if (walletPay || payAmount.compareTo(BigDecimal.ZERO) <= 0) {
            if (payAmount.compareTo(BigDecimal.ZERO) > 0) {
                walletBalancePayService.consume(userId, payAmount, WalletConstant.BIZ_TYPE_ORDER, indent.getId(),
                        "咨询订单支付", "订单 " + indent.getOrderNo());
            }
            onPaymentSuccess(indent.getOrderNo(), "WALLET_" + indent.getOrderNo());
            return "{\"channel\":\"wallet\",\"paid\":true,\"orderNo\":\"" + indent.getOrderNo() + "\"}";
        }

        try {
            UnifiedPayRequest request = buildPayRequest(indent, bo);
            if (Objects.equals(payChannel, PayChannel.WX)) {
                // 取消支付后再次拉起：先关闭未支付预下单，避免同商户单号冲突
                wechatPay.closeOrder(request.getAppId(), indent.getOrderNo());
            }
            return iPayService.unifiedPay(request);
        } catch (Exception e) {
            payRecordService.markPayFail(indent.getOrderNo());
            log.error("拉起支付失败 orderId={}", bo.getOrderId(), e);
            String tip = e.getMessage();
            if (StringUtils.isNotBlank(tip) && tip.length() < 120) {
                throw new BizException("支付失败: " + tip);
            }
            throw new BizException("支付失败");
        }
    }

    @Override
    public IndentPayResultVo payResult(Long orderId, Long userId) {
        if (orderId == null) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        Indent indent = requireOwnedIndent(orderId, userId);
        IndentPayResultVo vo = new IndentPayResultVo();
        vo.setOrderStatus(indent.getOrderStatus());
        vo.setPaid(!Objects.equals(indent.getOrderStatus(), OrderStatus.UNPAID.getCode()));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onPaymentSuccess(String orderNo, String tradeNo) {
        if (StringUtils.isBlank(orderNo)) {
            return;
        }
        Indent indent = iIndentService.getOne(new LambdaQueryWrapper<Indent>()
                .eq(Indent::getOrderNo, orderNo).last("LIMIT 1"));
        if (indent == null) {
            log.warn("支付回调订单不存在 orderNo={}", orderNo);
            return;
        }
        if (!Objects.equals(indent.getOrderStatus(), OrderStatus.UNPAID.getCode())) {
            log.info("支付回调幂等跳过 orderNo={} status={}", orderNo, indent.getOrderStatus());
            return;
        }
        if (!OrderStatusTransition.canTransit(OrderStatus.UNPAID, OrderStatus.PENDING_CONSULT)) {
            throw new BizException(ConsultingBizError.ORDER_STATUS_NOT_ALLOWED);
        }

        indent.setOrderStatus(OrderStatus.PENDING_CONSULT.getCode());
        indent.setPayTradeNo(tradeNo);
        indent.setPayTime(LocalDateTime.now());
        iIndentService.updateById(indent);

        ChatSession session = new ChatSession();
        session.setOrderId(indent.getId());
        session.setUserId(indent.getUserId());
        session.setPractitionerId(indent.getPractitionerId());
        iChatSessionService.save(session);

        indent.setSessionId(session.getId());
        iIndentService.updateById(indent);

        if (indent.getCouponId() != null) {
            couponBizService.markUsed(indent.getCouponId(), indent.getUserId());
        }
        if (indent.getAppointTime() != null) {
            ensureScheduleLocked(indent.getPractitionerId(), indent.getAppointTime(), indent.getId());
        }
        payRecordService.markPaySuccess(orderNo, indent.getPayChannel(), tradeNo);
        systemNoticePublisher.notifyOrderPaid(indent);
        log.info("订单支付成功 orderNo={} tradeNo={} sessionId={}", orderNo, tradeNo, session.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean tryOnPaymentSuccess(String orderNo, String tradeNo) {
        if (StringUtils.isBlank(orderNo)) {
            return false;
        }
        Indent indent = iIndentService.getOne(new LambdaQueryWrapper<Indent>()
                .eq(Indent::getOrderNo, orderNo).last("LIMIT 1"));
        if (indent == null) {
            return false;
        }
        onPaymentSuccess(orderNo, tradeNo);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeExpiredUnpaidOrders() {
        LocalDateTime now = LocalDateTime.now();
        List<Indent> expired = iIndentService.list(new LambdaQueryWrapper<Indent>()
                .eq(Indent::getOrderStatus, OrderStatus.UNPAID.getCode())
                .isNotNull(Indent::getExpireTime)
                .lt(Indent::getExpireTime, now));
        for (Indent indent : expired) {
            cancelUnpaidOrder(indent, "超时未支付自动取消");
        }
    }

    @Override
    public IPage<IndentCardVo> userPage(IndentUserPageBo bo, Long userId) {
        if (bo.getOrderStatus() != null && !ConsultingEnumValidator.isValidOrderStatus(bo.getOrderStatus())) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        Page<Indent> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<Indent> wrapper = new LambdaQueryWrapper<Indent>()
                .eq(Indent::getUserId, userId)
                .eq(bo.getOrderStatus() != null, Indent::getOrderStatus, bo.getOrderStatus())
                .orderByDesc(Indent::getCreateTime);
        IPage<Indent> entityPage = iIndentService.page(page, wrapper);
        return PageUtil.copyPage(entityPage, assembleCardList(entityPage.getRecords(), userId));
    }

    @Override
    public IndentInfoVo getIndentInfo(Long orderId, Long indentId, Long userId) {
        Long resolvedId = IndentOrderSupport.resolveOrderId(orderId, indentId);
        if (resolvedId == null) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        Indent indent = requireAccessibleIndent(resolvedId, userId);
        return buildIndentInfo(indent, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(IndentCancelBo bo, Long userId) {
        if (bo.getOrderId() == null) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        Indent indent = requireOwnedIndent(bo.getOrderId(), userId);
        Integer status = indent.getOrderStatus();
        if (Objects.equals(status, OrderStatus.UNPAID.getCode())) {
            if (!OrderStatusTransition.canTransit(OrderStatus.UNPAID, OrderStatus.CANCELLED)) {
                throw new BizException(ConsultingBizError.ORDER_STATUS_NOT_ALLOWED);
            }
            cancelUnpaidOrder(indent, StringUtils.defaultIfBlank(bo.getReason(), "用户取消订单"));
            return;
        }
        if (Objects.equals(status, OrderStatus.PENDING_CONSULT.getCode())) {
            applyUserRefund(indent, bo.getReason(), userId);
            return;
        }
        throw new BizException(ConsultingBizError.ORDER_STATUS_NOT_ALLOWED);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refundApply(IndentRefundApplyBo bo, Long userId) {
        if (bo.getOrderId() == null || StringUtils.isBlank(bo.getReason())) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        Indent indent = requireOwnedIndent(bo.getOrderId(), userId);
        Integer status = indent.getOrderStatus();
        if (!Objects.equals(status, OrderStatus.PENDING_CONSULT.getCode())
                && !Objects.equals(status, OrderStatus.CONSULTING.getCode())) {
            throw new BizException(ConsultingBizError.ORDER_STATUS_NOT_ALLOWED);
        }
        applyUserRefund(indent, bo.getReason(), userId);
    }

    /**
     * 会员周期内 1 次：待咨询订单免审全额原路退；否则进入退款审核。
     */
    private void applyUserRefund(Indent indent, String reason, Long userId) {
        if (Objects.equals(indent.getOrderStatus(), OrderStatus.PENDING_CONSULT.getCode())
                && tryVipFreeCancelRefund(indent, reason, userId)) {
            return;
        }
        applyRefundTransition(indent, reason);
    }

    private boolean tryVipFreeCancelRefund(Indent indent, String reason, Long userId) {
        UserEntity user = iUserService.getById(userId);
        if (!VipSupport.isActiveVip(user)) {
            return false;
        }
        if (user.getVipFreeCancelUsed() != null && user.getVipFreeCancelUsed() == 1) {
            return false;
        }
        if (!OrderStatusTransition.canTransit(OrderStatus.PENDING_CONSULT, OrderStatus.REFUNDED)) {
            return false;
        }
        indent.setRefundFromStatus(indent.getOrderStatus());
        indent.setRefundReason(StringUtils.defaultIfBlank(
                StringUtils.trimToNull(reason), "会员无理由取消（待咨询免审）"));
        indent.setRefundRejectReason(null);
        channelRefundService.refundIndent(indent);
        indent.setOrderStatus(OrderStatus.REFUNDED.getCode());
        iIndentService.updateById(indent);

        UserEntity userUpdate = new UserEntity();
        userUpdate.setUserId(userId);
        userUpdate.setVipFreeCancelUsed(1);
        iUserService.updateById(userUpdate);

        unlockScheduleSlot(indent.getId());
        if (indent.getCouponId() != null) {
            couponBizService.restoreCoupon(indent.getCouponId(), indent.getUserId());
        }
        systemNoticePublisher.notifyRefundSuccess(indent);
        return true;
    }

    @Override
    public IPage<IndentCardVo> myConsultingPage(IndentMyConsultingPageBo bo, Long userId) {
        if (bo.getStatus() != null && !ConsultingEnumValidator.isValidOrderStatus(bo.getStatus())) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        Page<Indent> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<Indent> wrapper = new LambdaQueryWrapper<Indent>()
                .eq(Indent::getUserId, userId)
                .orderByDesc(Indent::getCreateTime);
        if (bo.getStatus() != null) {
            wrapper.eq(Indent::getOrderStatus, bo.getStatus());
        } else {
            wrapper.in(Indent::getOrderStatus, Arrays.asList(
                    OrderStatus.PENDING_CONSULT.getCode(),
                    OrderStatus.CONSULTING.getCode(),
                    OrderStatus.PENDING_EVALUATE.getCode()));
        }
        IPage<Indent> entityPage = iIndentService.page(page, wrapper);
        return PageUtil.copyPage(entityPage, assembleCardList(entityPage.getRecords(), userId));
    }

    @Override
    public IPage<IndentPractitionerCardVo> practitionerPage(IndentPractitionerPageBo bo, Long userId) {
        Practitioner practitioner = requireApprovedPractitionerByUserId(userId);
        if (bo.getStatus() != null && !ConsultingEnumValidator.isValidOrderStatus(bo.getStatus())) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        Page<Indent> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<Indent> wrapper = new LambdaQueryWrapper<Indent>()
                .eq(Indent::getPractitionerId, practitioner.getId())
                .orderByDesc(Indent::getCreateTime);
        // status=3：律师「已咨询」Tab，含待评价+已完成
        if (Objects.equals(bo.getStatus(), OrderStatus.PENDING_EVALUATE.getCode())) {
            wrapper.in(Indent::getOrderStatus,
                    OrderStatus.PENDING_EVALUATE.getCode(),
                    OrderStatus.COMPLETED.getCode());
        } else if (bo.getStatus() != null) {
            wrapper.eq(Indent::getOrderStatus, bo.getStatus());
        }
        IPage<Indent> entityPage = iIndentService.page(page, wrapper);
        return PageUtil.copyPage(entityPage, assemblePractitionerCardList(entityPage.getRecords()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public IndentStartVo start(IndentOrderActionBo bo, Long userId) {
        Long orderId = IndentOrderSupport.resolveOrderId(bo.getOrderId(), bo.getIndentId());
        if (orderId == null) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        Practitioner practitioner = requireApprovedPractitionerByUserId(userId);
        Indent indent = iIndentService.getById(orderId);
        if (indent == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (!Objects.equals(indent.getPractitionerId(), practitioner.getId())) {
            throw new BizException(SystemErrorCode.FORBIDDEN);
        }
        if (!Objects.equals(indent.getOrderStatus(), OrderStatus.PENDING_CONSULT.getCode())) {
            throw new BizException(ConsultingBizError.ORDER_STATUS_NOT_ALLOWED);
        }
        if (!OrderStatusTransition.canTransit(OrderStatus.PENDING_CONSULT, OrderStatus.CONSULTING)) {
            throw new BizException(ConsultingBizError.ORDER_STATUS_NOT_ALLOWED);
        }
        indent.setOrderStatus(OrderStatus.CONSULTING.getCode());
        iIndentService.updateById(indent);
        systemNoticePublisher.notifyOrderStart(indent);

        IndentStartVo vo = new IndentStartVo();
        vo.setSessionId(indent.getSessionId());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void finishIndent(IndentOrderActionBo bo, Long userId) {
        Long orderId = IndentOrderSupport.resolveOrderId(bo.getOrderId(), bo.getIndentId());
        if (orderId == null) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        Indent indent = requireAccessibleIndent(orderId, userId);
        if (!Objects.equals(indent.getOrderStatus(), OrderStatus.CONSULTING.getCode())) {
            throw new BizException(ConsultingBizError.ORDER_STATUS_NOT_ALLOWED);
        }
        if (!OrderStatusTransition.canTransit(OrderStatus.CONSULTING, OrderStatus.PENDING_EVALUATE)) {
            throw new BizException(ConsultingBizError.ORDER_STATUS_NOT_ALLOWED);
        }
        indent.setOrderStatus(OrderStatus.PENDING_EVALUATE.getCode());
        iIndentService.updateById(indent);
        bumpPractitionerServiceCount(indent.getPractitionerId());
    }

    /** 咨询结束时累加律师服务人次（详情页「服务人数」依赖此字段） */
    private void bumpPractitionerServiceCount(Long practitionerId) {
        if (practitionerId == null) {
            return;
        }
        iPractitionerService.update(
                null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Practitioner>()
                        .eq(Practitioner::getId, practitionerId)
                        .setSql("service_count = IFNULL(service_count, 0) + 1"));
    }

    private void applyRefundTransition(Indent indent, String reason) {
        OrderStatus from = OrderStatus.fromCode(indent.getOrderStatus());
        if (!OrderStatusTransition.canTransit(from, OrderStatus.REFUNDING)) {
            throw new BizException(ConsultingBizError.ORDER_STATUS_NOT_ALLOWED);
        }
        indent.setRefundFromStatus(indent.getOrderStatus());
        if (StringUtils.isNotBlank(reason)) {
            indent.setRefundReason(reason.trim());
        }
        indent.setRefundRejectReason(null);
        indent.setOrderStatus(OrderStatus.REFUNDING.getCode());
        iIndentService.updateById(indent);
        unlockScheduleSlot(indent.getId());
        systemNoticePublisher.notifyRefundApplied(indent);
    }

    private List<IndentCardVo> assembleCardList(List<Indent> indents, Long viewerUserId) {
        if (indents == null || indents.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, Practitioner> practitionerMap = loadPractitionerMap(indents);
        Map<Long, ConsultingProfile> profileMap = loadProfileMap(indents);
        List<IndentCardVo> result = new ArrayList<>(indents.size());
        for (Indent indent : indents) {
            Practitioner practitioner = practitionerMap.get(indent.getPractitionerId());
            ConsultingProfile profile = profileMap.get(indent.getProfileId());
            result.add(toCardVo(indent, practitioner, profile));
        }
        return result;
    }

    private List<IndentPractitionerCardVo> assemblePractitionerCardList(List<Indent> indents) {
        if (indents == null || indents.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, ConsultingProfile> profileMap = loadProfileMap(indents);
        List<Long> userIds = indents.stream().map(Indent::getUserId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, UserEntity> userMap = userIds.isEmpty() ? Collections.emptyMap()
                : iUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u, (a, b) -> a));
        List<Long> orderIds = indents.stream().map(Indent::getId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, Evaluate> evaluateMap = orderIds.isEmpty() ? Collections.emptyMap()
                : iEvaluateService.list(new LambdaQueryWrapper<Evaluate>().in(Evaluate::getOrderId, orderIds))
                .stream().collect(Collectors.toMap(Evaluate::getOrderId, e -> e, (a, b) -> a));
        List<IndentPractitionerCardVo> result = new ArrayList<>(indents.size());
        for (Indent indent : indents) {
            ConsultingProfile profile = profileMap.get(indent.getProfileId());
            UserEntity user = userMap.get(indent.getUserId());
            Evaluate evaluate = evaluateMap.get(indent.getId());
            IndentPractitionerCardVo vo = new IndentPractitionerCardVo();
            vo.setOrderId(indent.getId());
            vo.setSessionId(indent.getSessionId());
            vo.setAppointTime(indent.getAppointTime() != null ? indent.getAppointTime() : indent.getCreateTime());
            vo.setConsultType(indent.getConsultType());
            vo.setConsultTypeText(IndentOrderSupport.consultTypeText(indent.getConsultType()));
            vo.setOrderStatus(indent.getOrderStatus());
            vo.setStatusText(IndentOrderSupport.orderStatusText(indent.getOrderStatus()));
            vo.setStatusColor(IndentOrderSupport.statusColor(indent.getOrderStatus()));
            vo.setDescription(IndentOrderSupport.abbreviateDescription(indent.getDescription()));
            if (profile != null) {
                vo.setUserName(profile.getName());
                vo.setUserAge(profile.getAge());
                vo.setUserSex(profile.getSex());
            }
            if (user != null) {
                vo.setUserAvatar(user.getAvatar());
                if (Objects.equals(indent.getConsultType(), ConsultType.PHONE.getCode())
                        && IndentOrderSupport.isPhoneVisibleStatus(indent.getOrderStatus())) {
                    vo.setPhoneNumber(user.getPhone());
                }
            }
            if (evaluate != null) {
                vo.setEvaluateStar(evaluate.getStar());
                vo.setSatisfactionText(IndentOrderSupport.satisfactionText(evaluate.getStar()));
                vo.setStatusText(vo.getSatisfactionText());
                vo.setStatusColor(IndentOrderSupport.satisfactionColor(evaluate.getStar()));
            } else if (Objects.equals(indent.getOrderStatus(), OrderStatus.PENDING_EVALUATE.getCode())
                    || Objects.equals(indent.getOrderStatus(), OrderStatus.COMPLETED.getCode())) {
                vo.setSatisfactionText("待评价");
                vo.setStatusText("待评价");
                vo.setStatusColor(IndentOrderSupport.satisfactionColor(null));
            }
            result.add(vo);
        }
        return result;
    }

    private IndentCardVo toCardVo(Indent indent, Practitioner practitioner, ConsultingProfile profile) {
        IndentCardVo vo = new IndentCardVo();
        vo.setOrderId(indent.getId());
        vo.setOrderNo(indent.getOrderNo());
        vo.setOrderStatus(indent.getOrderStatus());
        vo.setOrderStatusText(IndentOrderSupport.orderStatusText(indent.getOrderStatus()));
        vo.setPayAmount(indent.getPayAmount());
        vo.setConsultType(indent.getConsultType());
        vo.setConsultTypeText(IndentOrderSupport.consultTypeText(indent.getConsultType()));
        vo.setDescription(IndentOrderSupport.abbreviateDescription(indent.getDescription()));
        vo.setAppointTime(indent.getAppointTime());
        vo.setCreateTime(indent.getCreateTime());
        vo.setSessionId(indent.getSessionId());
        vo.setButtons(IndentOrderSupport.resolveUserButtons(indent.getOrderStatus()));
        if (practitioner != null) {
            vo.setPractitionerId(practitioner.getId());
            vo.setPractitionerName(practitioner.getName());
            vo.setPractitionerAvatar(practitioner.getAvatar());
            IndentOrderSupport.fillPhoneFields(vo, indent, practitioner);
            if (StringUtils.isNotBlank(vo.getPhoneNumber()) && vo.getButtons() != null
                    && !vo.getButtons().contains("call")) {
                vo.getButtons().add("call");
            }
        }
        if (profile != null) {
            vo.setPatientName(profile.getName());
            vo.setPatientSex(profile.getSex());
            vo.setPatientAge(profile.getAge());
        }
        return vo;
    }

    private IndentInfoVo buildIndentInfo(Indent indent, Long viewerUserId) {
        Practitioner practitioner = iPractitionerService.getById(indent.getPractitionerId());
        ConsultingProfile profile = indent.getProfileId() == null
                ? null : iConsultingProfileService.getById(indent.getProfileId());
        UserEntity patientUser = indent.getUserId() == null ? null : iUserService.getById(indent.getUserId());
        boolean asPractitioner = practitioner != null
                && Objects.equals(practitioner.getUserId(), viewerUserId);

        IndentInfoVo vo = new IndentInfoVo();
        vo.setIndentId(indent.getId());
        vo.setOrderId(indent.getId());
        vo.setOrderNo(indent.getOrderNo());
        vo.setIndentNumber(indent.getOrderNo());
        vo.setOrderStatus(indent.getOrderStatus());
        vo.setConsultType(indent.getConsultType());
        vo.setConsultTypeText(IndentOrderSupport.consultTypeText(indent.getConsultType()));
        vo.setEffectiveTime(IndentOrderSupport.DEFAULT_EFFECTIVE_HOURS);
        vo.setDescription(indent.getDescription());
        vo.setImages(parseImagesJson(indent.getImagesJson()));
        vo.setAppointTime(indent.getAppointTime());
        vo.setPayChannel(indent.getPayChannel());
        vo.setPayChannelText(PayChannelSupport.channelText(indent.getPayChannel()));
        vo.setPayAmount(indent.getPayAmount());
        vo.setOriginalAmount(indent.getOriginalAmount());
        vo.setOrderStatusText(IndentOrderSupport.orderStatusText(indent.getOrderStatus()));
        vo.setCreateTime(indent.getCreateTime());
        vo.setSessionId(indent.getSessionId());
        vo.setChatStatus(ChatSupport.chatStatusValue(indent.getOrderStatus()));
        vo.setViewRole(asPractitioner ? "practitioner" : "user");
        if (!asPractitioner) {
            List<String> buttons = IndentOrderSupport.resolveUserButtons(indent.getOrderStatus());
            vo.setButtons(buttons);
        }

        if (profile != null) {
            vo.setPatientName(profile.getName());
            vo.setPatientSex(profile.getSex());
            vo.setPatientAge(profile.getAge());
        }
        if (patientUser != null) {
            vo.setPatientAvatar(patientUser.getAvatar());
        }
        if (practitioner != null) {
            vo.setDoctorName(practitioner.getName());
            vo.setDoctorTitle(practitioner.getTitles());
            vo.setRealAvatar(practitioner.getAvatar());
            // departmentName 留给科室/擅长，避免与职称重复占满顶栏
            vo.setDepartmentName(null);
            vo.setFinalScore(practitioner.getScore());
            vo.setServiceCount(practitioner.getServiceCount());
            vo.setShopState(practitioner.getOnlineStatus());
            vo.setOnlineStatus(practitioner.getOnlineStatus());
            vo.setRiderUserId(practitioner.getUserId());
            vo.setPractitionerUserId(practitioner.getUserId());
            vo.setPractitionerId(practitioner.getId());
            vo.setFollow(isFollowed(viewerUserId, practitioner.getId()));
            IndentOrderSupport.fillPhoneFieldsForInfo(vo, indent, practitioner, patientUser, asPractitioner);
            if (!asPractitioner && StringUtils.isNotBlank(vo.getPhoneNumber())
                    && vo.getButtons() != null && !vo.getButtons().contains("call")) {
                vo.getButtons().add("call");
            }
        }

        Evaluate evaluate = iEvaluateService.getOne(new LambdaQueryWrapper<Evaluate>()
                .eq(Evaluate::getOrderId, indent.getId()).last("LIMIT 1"));
        if (evaluate != null) {
            IndentEvaluateBriefVo brief = toEvaluateBrief(evaluate);
            vo.setEvaluateObj(brief);
            vo.setEvaluate(brief);
        }
        return vo;
    }

    private IndentEvaluateBriefVo toEvaluateBrief(Evaluate evaluate) {
        IndentEvaluateBriefVo brief = new IndentEvaluateBriefVo();
        brief.setStar(evaluate.getStar());
        brief.setSatisfactionFlag(evaluate.getStar());
        brief.setTags(evaluate.getTags());
        brief.setEvaluateTags(evaluate.getTags());
        brief.setContent(evaluate.getContent());
        brief.setEvaluateMessage(evaluate.getContent());
        return brief;
    }

    private boolean isFollowed(Long userId, Long practitionerId) {
        if (userId == null || practitionerId == null) {
            return false;
        }
        return iUserFollowService.count(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getUserId, userId)
                .eq(UserFollow::getPractitionerId, practitionerId)) > 0;
    }

    private Map<Long, Practitioner> loadPractitionerMap(List<Indent> indents) {
        List<Long> ids = indents.stream().map(Indent::getPractitionerId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return iPractitionerService.listByIds(ids).stream()
                .collect(Collectors.toMap(Practitioner::getId, p -> p, (a, b) -> a));
    }

    private Map<Long, ConsultingProfile> loadProfileMap(List<Indent> indents) {
        List<Long> ids = indents.stream().map(Indent::getProfileId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return iConsultingProfileService.listByIds(ids).stream()
                .collect(Collectors.toMap(ConsultingProfile::getId, p -> p, (a, b) -> a));
    }

    private List<String> parseImagesJson(String imagesJson) {
        if (StringUtils.isBlank(imagesJson)) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(imagesJson, new TypeReference<List<String>>() {
            });
        } catch (JsonProcessingException e) {
            return Collections.emptyList();
        }
    }

    private Indent requireAccessibleIndent(Long orderId, Long userId) {
        Indent indent = iIndentService.getById(orderId);
        if (indent == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (Objects.equals(indent.getUserId(), userId)) {
            return indent;
        }
        Practitioner practitioner = iPractitionerService.getOne(new QueryWrapper<Practitioner>().lambda()
                .eq(Practitioner::getUserId, userId).last("LIMIT 1"));
        if (practitioner != null && Objects.equals(practitioner.getId(), indent.getPractitionerId())) {
            return indent;
        }
        throw new BizException(AppError.INFO_NOT_FOUND);
    }

    private Practitioner requireApprovedPractitionerByUserId(Long userId) {
        Practitioner practitioner = iPractitionerService.getOne(new QueryWrapper<Practitioner>().lambda()
                .eq(Practitioner::getUserId, userId).last("LIMIT 1"));
        if (practitioner == null || !AuditStatus.APPROVED.getCode().equals(practitioner.getAuditStatus())) {
            throw new BizException(ConsultingBizError.NOT_CERTIFIED_PRACTITIONER);
        }
        return practitioner;
    }

    private void cancelUnpaidOrder(Indent indent, String reason) {
        if (!Objects.equals(indent.getOrderStatus(), OrderStatus.UNPAID.getCode())) {
            return;
        }
        indent.setOrderStatus(OrderStatus.CANCELLED.getCode());
        iIndentService.updateById(indent);
        if (indent.getCouponId() != null) {
            couponBizService.restoreCoupon(indent.getCouponId(), indent.getUserId());
        }
        unlockScheduleSlot(indent.getId());
        systemNoticePublisher.notifyOrderCancel(indent, reason);
        log.info("超时关单 orderId={} orderNo={}", indent.getId(), indent.getOrderNo());
    }

    private IndentPreviewVo buildBasePreview(Practitioner practitioner, Integer consultType, Long userId) {
        IndentPreviewVo vo = new IndentPreviewVo();
        vo.setGraphicPrice(practitioner.getGraphicPrice());
        vo.setPhonePrice(practitioner.getPhonePrice());
        vo.setIsVip(isActiveVip(userId));
        vo.setCanOrder(true);
        vo.setOnlineStatus(practitioner.getOnlineStatus() == null ? 0 : practitioner.getOnlineStatus());

        if (Objects.equals(practitioner.getUserId(), userId)) {
            vo.setCanOrder(false);
            vo.setForbidReason(ConsultingBizError.CANNOT_BOOK_SELF.getMessage());
            return vo;
        }
        if (!ConsultingEnumValidator.isValidConsultType(consultType)) {
            vo.setCanOrder(false);
            vo.setForbidReason("咨询类型无效");
        }
        return vo;
    }

    private void validatePreviewParams(IndentPreviewBo bo) {
        if (bo.getPractitionerId() == null
                || !ConsultingEnumValidator.isValidConsultType(bo.getConsultType())) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
    }

    private void validateCreateParams(IndentCreateBo bo) {
        if (bo.getPractitionerId() == null) {
            throw new BizException("请选择律师");
        }
        if (bo.getProfileId() == null) {
            throw new BizException("请选择当事人");
        }
        if (!ConsultingEnumValidator.isValidConsultType(bo.getConsultType())) {
            throw new BizException("咨询类型无效");
        }
        if (StringUtils.isBlank(bo.getDescription())) {
            throw new BizException("请填写情况描述");
        }
        // 电话咨询允许暂不选预约时间（下单后与律师协商）
        if (bo.getImageUrls() != null && bo.getImageUrls().size() > MAX_IMAGE_COUNT) {
            throw new BizException("图片最多上传" + MAX_IMAGE_COUNT + "张");
        }
    }

    private Practitioner requireApprovedPractitioner(Long practitionerId) {
        Practitioner practitioner = iPractitionerService.getById(practitionerId);
        if (practitioner == null || !AuditStatus.APPROVED.getCode().equals(practitioner.getAuditStatus())) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return practitioner;
    }

    private void assertNotBookSelf(Practitioner practitioner, Long userId) {
        if (Objects.equals(practitioner.getUserId(), userId)) {
            throw new BizException(ConsultingBizError.CANNOT_BOOK_SELF);
        }
    }

    private ConsultingProfile requireOwnedProfile(Long profileId, Long userId) {
        ConsultingProfile profile = iConsultingProfileService.getById(profileId);
        if (profile == null || !Objects.equals(profile.getUserId(), userId)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return profile;
    }

    private Indent requireOwnedIndent(Long orderId, Long userId) {
        Indent indent = iIndentService.getById(orderId);
        if (indent == null || !Objects.equals(indent.getUserId(), userId)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return indent;
    }

    private boolean isActiveVip(Long userId) {
        UserEntity user = iUserService.getById(userId);
        return VipSupport.isActiveVip(user);
    }

    private BigDecimal resolveVipDiscountRate(Long userId, Integer consultType) {
        VipPlan plan = resolveActiveUserVipPlan(userId);
        if (plan == null) {
            return IndentPricingHelper.DEFAULT_VIP_DISCOUNT_RATE;
        }
        BigDecimal rate = Objects.equals(consultType, ConsultType.PHONE.getCode())
                ? plan.getPhoneDiscountRate()
                : plan.getGraphicDiscountRate();
        return IndentPricingHelper.normalizeDiscountRate(rate);
    }

    /** 取用户最近一笔已支付的用户端会员套餐，用于图文/电话折扣 */
    private VipPlan resolveActiveUserVipPlan(Long userId) {
        if (userId == null || iVipOrderService == null || iVipPlanService == null) {
            return null;
        }
        VipOrder order = iVipOrderService.getOne(new LambdaQueryWrapper<VipOrder>()
                .eq(VipOrder::getUserId, userId)
                .eq(VipOrder::getTargetRole, VipTargetRole.USER.getCode())
                .eq(VipOrder::getOrderStatus, VipOrderStatus.PAID.getCode())
                .orderByDesc(VipOrder::getPayTime)
                .orderByDesc(VipOrder::getId)
                .last("LIMIT 1"));
        if (order == null || order.getPlanId() == null) {
            return null;
        }
        return iVipPlanService.getById(order.getPlanId());
    }

    private CouponUser loadCouponIfPresent(Long couponId, Long userId) {
        if (couponId == null) {
            return null;
        }
        CouponUser coupon = iCouponUserService.getById(couponId);
        if (coupon == null || !Objects.equals(coupon.getUserId(), userId)) {
            throw new BizException(ConsultingBizError.COUPON_UNAVAILABLE);
        }
        return coupon;
    }

    private void assertSlotAvailable(Long practitionerId, LocalDateTime appointTime) {
        LocalDateTime normalized = ScheduleSlotGenerator.normalizeSlotStart(appointTime);
        if (normalized == null || !normalized.isAfter(LocalDateTime.now())) {
            throw new BizException(ConsultingBizError.SLOT_UNAVAILABLE);
        }
        Set<LocalDateTime> occupied = scheduleBizService.loadOccupiedStarts(
                practitionerId, normalized, normalized.plusMinutes(1));
        if (occupied.contains(normalized)) {
            throw new BizException(ConsultingBizError.SLOT_UNAVAILABLE);
        }
    }

    private void lockScheduleSlot(Long practitionerId, LocalDateTime appointTime, Long orderId) {
        LocalDateTime start = ScheduleSlotGenerator.normalizeSlotStart(appointTime);
        ScheduleSlot slot = iScheduleSlotService.getOne(new LambdaQueryWrapper<ScheduleSlot>()
                .eq(ScheduleSlot::getPractitionerId, practitionerId)
                .eq(ScheduleSlot::getStartTime, start)
                .last("LIMIT 1"));
        if (slot == null) {
            slot = new ScheduleSlot();
            slot.setPractitionerId(practitionerId);
            slot.setStartTime(start);
            slot.setEndTime(start.plusMinutes(30));
        }
        slot.setLockedOrderId(orderId);
        if (slot.getId() == null) {
            iScheduleSlotService.save(slot);
        } else {
            iScheduleSlotService.updateById(slot);
        }
    }

    private void ensureScheduleLocked(Long practitionerId, LocalDateTime appointTime, Long orderId) {
        LocalDateTime start = ScheduleSlotGenerator.normalizeSlotStart(appointTime);
        ScheduleSlot slot = iScheduleSlotService.getOne(new LambdaQueryWrapper<ScheduleSlot>()
                .eq(ScheduleSlot::getPractitionerId, practitionerId)
                .eq(ScheduleSlot::getStartTime, start)
                .last("LIMIT 1"));
        if (slot == null || !Objects.equals(slot.getLockedOrderId(), orderId)) {
            lockScheduleSlot(practitionerId, appointTime, orderId);
        }
    }

    private void unlockScheduleSlot(Long orderId) {
        List<ScheduleSlot> slots = iScheduleSlotService.list(new LambdaQueryWrapper<ScheduleSlot>()
                .eq(ScheduleSlot::getLockedOrderId, orderId));
        for (ScheduleSlot slot : slots) {
            slot.setLockedOrderId(null);
            iScheduleSlotService.updateById(slot);
        }
    }

    private UnifiedPayRequest buildPayRequest(Indent indent, IndentPayBo bo) {
        PayChannel payChannel = PayChannel.fromCode(bo.getChannel());
        BusinessType businessType = BusinessType.CONSULT_ORDER;
        UnifiedPayRequest.UnifiedPayRequestBuilder builder = UnifiedPayRequest.builder()
                .orderNo(indent.getOrderNo())
                .tradeType(bo.getTradeType())
                .amount(indent.getPayAmount())
                .channel(bo.getChannel())
                .returnUrl(bo.getRedirectUri())
                .clientIp(PayChannelSupport.clientIp())
                .openId(bo.getOpenId())
                .notifyUrl(PayChannelSupport.notifyUrl(payChannel.getValue()))
                .subject(businessType.getDesc());
        if (Objects.equals(payChannel, PayChannel.WX)) {
            builder.appId(PayChannelSupport.wxAppId(bo.getTradeType(), bo.getWxScene()));
        }
        return builder.build();
    }

    private String toImagesJson(List<String> imageUrls) {
        if (imageUrls == null || imageUrls.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(imageUrls);
        } catch (JsonProcessingException e) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
    }

    private IndentCreateVo toCreateVo(Indent indent) {
        IndentCreateVo vo = new IndentCreateVo();
        vo.setOrderId(indent.getId());
        vo.setOrderNo(indent.getOrderNo());
        vo.setPayAmount(indent.getPayAmount());
        vo.setOrderStatus(indent.getOrderStatus());
        vo.setExpireTime(indent.getExpireTime());
        return vo;
    }

    private static BigDecimal nzAmount(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : amount.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 供统一支付业务校验调用
     */
    public Indent requireUnpaidIndentByOrderNo(String orderNo) {
        Indent indent = iIndentService.getOne(new LambdaQueryWrapper<Indent>()
                .eq(Indent::getOrderNo, orderNo).last("LIMIT 1"));
        if (indent == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (!Objects.equals(indent.getOrderStatus(), OrderStatus.UNPAID.getCode())) {
            throw new BizException(ConsultingBizError.ORDER_STATUS_NOT_ALLOWED);
        }
        return indent;
    }

    /**
     * 供统一支付入参组装
     */
    public BusinessParam buildConsultPayParam(Indent indent, BusinessParam param) {
        param.setOrderNo(indent.getOrderNo());
        param.setAmount(indent.getPayAmount());
        param.setUserId(indent.getUserId());
        return param;
    }
}
