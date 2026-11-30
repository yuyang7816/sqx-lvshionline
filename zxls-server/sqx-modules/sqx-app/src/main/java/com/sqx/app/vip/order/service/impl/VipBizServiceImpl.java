package com.sqx.app.vip.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.support.BizTimeoutConfigSupport;
import com.sqx.app.base.pay.domain.BusinessParam;
import com.sqx.app.base.pay.enums.BusinessType;
import com.sqx.app.base.pay.record.PayRecordConstant;
import com.sqx.app.base.pay.record.service.PayRecordService;
import com.sqx.app.base.pay.support.PayChannelSupport;
import com.sqx.app.wallet.constants.WalletConstant;
import com.sqx.app.wallet.pay.WalletBalancePayService;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.vip.common.enums.VipTargetRole;
import com.sqx.app.vip.order.db.service.IVipOrderService;
import com.sqx.app.vip.order.domain.bo.VipOrderCreateAndPayBo;
import com.sqx.app.vip.order.domain.entity.VipOrder;
import com.sqx.app.vip.order.domain.enums.VipOrderStatus;
import com.sqx.app.vip.order.domain.vo.VipMyInfoVo;
import com.sqx.app.vip.order.domain.vo.VipOrderCreateAndPayVo;
import com.sqx.app.vip.order.domain.vo.VipOrderPayResultVo;
import com.sqx.app.vip.order.service.VipBizService;
import com.sqx.app.vip.order.support.VipSupport;
import com.sqx.app.consulting.indent.support.IndentPricingHelper;
import com.sqx.app.consulting.notice.support.SystemNoticePublisher;
import com.sqx.app.referral.commission.service.ReferralSettleService;
import com.sqx.app.vip.plan.db.service.IVipPlanService;
import com.sqx.app.vip.plan.domain.entity.VipPlan;
import com.sqx.app.vip.rights.db.service.IVipRightsService;
import com.sqx.app.vip.rights.domain.entity.VipRights;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.pay.domain.UnifiedPayRequest;
import com.sqx.common.pay.enums.PayChannel;
import com.sqx.common.pay.enums.PayTradeType;
import com.sqx.common.pay.service.IPayService;
import com.sqx.system.db.service.ISysConfigService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 会员购买/开通业务实现（用户端 / 律师端拆分）
 */
@Slf4j
@Service
public class VipBizServiceImpl implements VipBizService {

    @Resource
    private IVipOrderService iVipOrderService;
    @Resource
    private IVipPlanService iVipPlanService;
    @Resource
    private IVipRightsService iVipRightsService;
    @Resource
    private IUserService iUserService;
    @Resource
    private IPayService iPayService;
    @Resource
    private WalletBalancePayService walletBalancePayService;
    @Resource
    private PayRecordService payRecordService;
    @Resource
    private SystemNoticePublisher systemNoticePublisher;
    @Resource
    private ReferralSettleService referralSettleService;
    @Resource
    private ISysConfigService iSysConfigService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public VipOrderCreateAndPayVo createAndPay(VipOrderCreateAndPayBo bo, Long userId) {
        return createAndPay(bo, userId, VipTargetRole.USER);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public VipOrderCreateAndPayVo createAndPay(VipOrderCreateAndPayBo bo, Long userId, VipTargetRole expectedRole) {
        if (bo.getPlanId() == null || StringUtils.isBlank(bo.getChannel())) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        VipTargetRole role = expectedRole == null ? VipTargetRole.USER : expectedRole;
        VipPlan plan = iVipPlanService.getById(bo.getPlanId());
        if (plan == null || plan.getAmount() == null || !hasValidDuration(plan)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        VipTargetRole planRole = VipTargetRole.fromCode(plan.getTargetRole());
        if (!role.matches(planRole.getCode())) {
            throw new BizException("套餐与当前会员类型不匹配");
        }

        VipOrder order = new VipOrder();
        order.setOrderNo(GenUtil.genOrderNo());
        order.setUserId(userId);
        order.setTargetRole(planRole.getCode());
        order.setPlanId(plan.getId());
        order.setPlanName(plan.getName());
        order.setMonth(plan.getMonth() == null ? 0 : plan.getMonth());
        order.setAmount(plan.getAmount());
        order.setOrderStatus(VipOrderStatus.UNPAID.getCode());
        order.setCreateTime(LocalDateTime.now());
        iVipOrderService.save(order);

        VipOrderCreateAndPayVo vo = new VipOrderCreateAndPayVo();
        vo.setOrderId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setPayAmount(order.getAmount());

        PayChannelSupport.rejectMock(bo.getChannel());
        PayChannel payChannel = PayChannel.fromCode(bo.getChannel());
        boolean walletPay = PayChannelSupport.isWallet(bo.getChannel());
        order.setPayChannel(payChannel.getValue());
        order.setPayTradeType(walletPay ? PayChannel.WALLET.getValue() : StringUtils.defaultIfBlank(bo.getTradeType(), PayTradeType.H5.getCode()));
        iVipOrderService.updateById(order);

        payRecordService.createOrUpdatePendingPay(userId, PayRecordConstant.BIZ_VIP, order.getId(),
                order.getOrderNo(), payChannel.getValue(), order.getPayTradeType(), order.getAmount(),
                planRole.getCode());

        String subject = planRole == VipTargetRole.PRACTITIONER ? "律师会员购买" : "会员购买";
        if (walletPay) {
            int detailRole = planRole == VipTargetRole.PRACTITIONER
                    ? WalletConstant.DETAIL_ROLE_PRACTITIONER
                    : WalletConstant.DETAIL_ROLE_USER;
            walletBalancePayService.consume(userId, order.getAmount(), WalletConstant.BIZ_TYPE_VIP, order.getId(),
                    subject, subject + "订单 " + order.getOrderNo(), detailRole);
            tryOnPaymentSuccess(order.getOrderNo(), "WALLET_" + order.getOrderNo());
            vo.setPayPayload("{\"channel\":\"wallet\",\"paid\":true,\"orderNo\":\"" + order.getOrderNo() + "\"}");
            return vo;
        }

        try {
            UnifiedPayRequest request = buildPayRequest(order, bo, subject);
            vo.setPayPayload(iPayService.unifiedPay(request));
        } catch (Exception e) {
            payRecordService.markPayFail(order.getOrderNo());
            log.error("会员订单拉起支付失败 orderNo={}", order.getOrderNo(), e);
            String tip = e.getMessage();
            if (StringUtils.isNotBlank(tip) && tip.length() < 120) {
                throw new BizException("支付失败: " + tip);
            }
            throw new BizException("支付失败");
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean tryOnPaymentSuccess(String orderNo, String tradeNo) {
        if (StringUtils.isBlank(orderNo)) {
            return false;
        }
        VipOrder order = iVipOrderService.getOne(new LambdaQueryWrapper<VipOrder>()
                .eq(VipOrder::getOrderNo, orderNo).last("LIMIT 1"));
        if (order == null) {
            return false;
        }
        if (!Objects.equals(order.getOrderStatus(), VipOrderStatus.UNPAID.getCode())) {
            log.info("会员支付回调幂等跳过 orderNo={} status={}", orderNo, order.getOrderStatus());
            return true;
        }

        order.setOrderStatus(VipOrderStatus.PAID.getCode());
        order.setTradeNo(tradeNo);
        order.setPayTime(LocalDateTime.now());
        iVipOrderService.updateById(order);

        VipTargetRole role = VipTargetRole.fromCode(order.getTargetRole());
        VipPlan paidPlan = iVipPlanService.getById(order.getPlanId());
        activateOrRenewVip(order.getUserId(), paidPlan, order.getMonth(), role);
        payRecordService.markPaySuccess(orderNo, order.getPayChannel(), tradeNo);
        UserEntity vipUser = iUserService.getById(order.getUserId());
        LocalDateTime expire = role == VipTargetRole.PRACTITIONER
                ? (vipUser == null ? null : vipUser.getPractitionerVipExpireTime())
                : (vipUser == null ? null : vipUser.getVipExpireTime());
        String vipName = StringUtils.defaultIfBlank(order.getPlanName(),
                role == VipTargetRole.PRACTITIONER ? "律师会员" : "会员");
        systemNoticePublisher.notifyVipActivated(order.getUserId(), vipName, expire, order.getId());
        referralSettleService.settleVip(order.getUserId(), order.getId(), order.getAmount(), order.getOrderNo());
        log.info("会员订单支付成功 orderNo={} tradeNo={} userId={} role={}",
                orderNo, tradeNo, order.getUserId(), role);
        return true;
    }

    @Override
    public VipOrderPayResultVo payResult(Long orderId, Long userId) {
        if (orderId == null) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        VipOrder order = requireOwnedVipOrder(orderId, userId);
        VipOrderPayResultVo vo = new VipOrderPayResultVo();
        vo.setOrderStatus(order.getOrderStatus());
        vo.setPaid(Objects.equals(order.getOrderStatus(), VipOrderStatus.PAID.getCode()));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeExpiredUnpaidOrders() {
        int minutes = BizTimeoutConfigSupport.vipPayExpireMinutes(iSysConfigService);
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(minutes);
        List<VipOrder> expired = iVipOrderService.list(new LambdaQueryWrapper<VipOrder>()
                .eq(VipOrder::getOrderStatus, VipOrderStatus.UNPAID.getCode())
                .lt(VipOrder::getCreateTime, deadline));
        for (VipOrder order : expired) {
            cancelUnpaidOrder(order, "超时未支付自动取消");
        }
    }

    @Override
    public VipMyInfoVo myInfo(Long userId) {
        return myInfo(userId, VipTargetRole.USER);
    }

    @Override
    public VipMyInfoVo myInfo(Long userId, VipTargetRole targetRole) {
        UserEntity user = iUserService.getById(userId);
        if (user == null) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }
        VipTargetRole role = targetRole == null ? VipTargetRole.USER : targetRole;
        VipMyInfoVo vo = new VipMyInfoVo();
        vo.setIsVip(VipSupport.isActive(user, role));
        if (role == VipTargetRole.PRACTITIONER) {
            vo.setExpireTime(user.getPractitionerVipExpireTime());
        } else {
            vo.setExpireTime(user.getVipExpireTime());
        }
        vo.setRightsBrief(buildRightsBrief(role));
        fillCurrentPlan(vo, userId, role);
        return vo;
    }

    private void fillCurrentPlan(VipMyInfoVo vo, Long userId, VipTargetRole role) {
        VipOrder order = iVipOrderService.getOne(new LambdaQueryWrapper<VipOrder>()
                .eq(VipOrder::getUserId, userId)
                .eq(VipOrder::getTargetRole, role.getCode())
                .eq(VipOrder::getOrderStatus, VipOrderStatus.PAID.getCode())
                .orderByDesc(VipOrder::getPayTime)
                .orderByDesc(VipOrder::getId)
                .last("LIMIT 1"));
        if (order == null) {
            return;
        }
        vo.setPlanId(order.getPlanId());
        vo.setPlanName(StringUtils.trimToNull(order.getPlanName()));
        if (order.getPlanId() == null) {
            return;
        }
        VipPlan plan = iVipPlanService.getById(order.getPlanId());
        if (plan == null) {
            return;
        }
        if (StringUtils.isBlank(vo.getPlanName())) {
            vo.setPlanName(StringUtils.trimToNull(plan.getName()));
        }
        if (role == VipTargetRole.USER) {
            BigDecimal graphic = IndentPricingHelper.normalizeDiscountRate(plan.getGraphicDiscountRate());
            BigDecimal phone = IndentPricingHelper.normalizeDiscountRate(plan.getPhoneDiscountRate());
            vo.setGraphicDiscountRate(graphic);
            vo.setPhoneDiscountRate(phone);
        }
    }

    @Override
    public void validatePayParam(BusinessParam param) {
        if (StringUtils.isBlank(param.getOrderNo())) {
            throw new BizException("订单号不能为空");
        }
        VipOrder order = requireUnpaidVipOrderByOrderNo(param.getOrderNo());
        if (param.getAmount() != null && order.getAmount() != null
                && param.getAmount().compareTo(order.getAmount()) != 0) {
            throw new BizException("订单金额不一致");
        }
        if (param.getUserId() != null && !Objects.equals(param.getUserId(), order.getUserId())) {
            throw new BizException("订单不属于当前用户");
        }
        if (param.getAmount() == null) {
            param.setAmount(order.getAmount());
        }
        log.info("会员订单支付校验通过 orderNo={}", param.getOrderNo());
    }

    public VipOrder requireUnpaidVipOrderByOrderNo(String orderNo) {
        VipOrder order = iVipOrderService.getOne(new LambdaQueryWrapper<VipOrder>()
                .eq(VipOrder::getOrderNo, orderNo).last("LIMIT 1"));
        if (order == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (!Objects.equals(order.getOrderStatus(), VipOrderStatus.UNPAID.getCode())) {
            throw new BizException("订单状态不允许支付");
        }
        return order;
    }

    private VipOrder requireOwnedVipOrder(Long orderId, Long userId) {
        VipOrder order = iVipOrderService.getById(orderId);
        if (order == null || !Objects.equals(order.getUserId(), userId)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return order;
    }

    private void cancelUnpaidOrder(VipOrder order, String reason) {
        if (order == null || !Objects.equals(order.getOrderStatus(), VipOrderStatus.UNPAID.getCode())) {
            return;
        }
        order.setOrderStatus(VipOrderStatus.CANCELLED.getCode());
        iVipOrderService.updateById(order);
        payRecordService.markPayFail(order.getOrderNo());
        log.info("会员超时关单 orderId={} orderNo={} reason={}", order.getId(), order.getOrderNo(), reason);
    }

    private void activateOrRenewVip(Long userId, VipPlan plan, Integer fallbackMonth, VipTargetRole role) {
        UserEntity user = iUserService.getById(userId);
        if (user == null) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }
        LocalDateTime now = LocalDateTime.now();
        boolean renewingActive = VipSupport.isActive(user, role);
        LocalDateTime base = VipSupport.resolveRenewBase(user, now, role);
        LocalDateTime newExpire = resolveNewExpire(base, plan, fallbackMonth);
        if (role == VipTargetRole.PRACTITIONER) {
            user.setPractitionerIsVip(1);
            user.setPractitionerVipExpireTime(newExpire);
        } else {
            user.setIsVip(1);
            user.setUserType(2);
            user.setVipExpireTime(newExpire);
            // 新开/过期后重开：重置周期内免审取消次数；续费叠加不重置
            if (!renewingActive) {
                user.setVipFreeCancelUsed(0);
            }
        }
        iUserService.updateById(user);
    }

    private boolean hasValidDuration(VipPlan plan) {
        return (plan.getDays() != null && plan.getDays() > 0)
                || (plan.getMonth() != null && plan.getMonth() > 0);
    }

    /** 有 days 按天续期（周卡等）；否则按月，保持用户端原逻辑 */
    private LocalDateTime resolveNewExpire(LocalDateTime base, VipPlan plan, Integer fallbackMonth) {
        if (plan != null && plan.getDays() != null && plan.getDays() > 0) {
            return base.plusDays(plan.getDays());
        }
        int month = plan != null && plan.getMonth() != null && plan.getMonth() > 0
                ? plan.getMonth()
                : (fallbackMonth == null || fallbackMonth <= 0 ? 1 : fallbackMonth);
        return base.plusMonths(month);
    }

    private String buildRightsBrief(VipTargetRole role) {
        List<VipRights> rights = iVipRightsService.list(new LambdaQueryWrapper<VipRights>()
                .eq(VipRights::getTargetRole, role.getCode())
                .orderByAsc(VipRights::getSort)
                .orderByAsc(VipRights::getId));
        if (rights.isEmpty()) {
            return role == VipTargetRole.PRACTITIONER
                    ? "让患者第一时间找到你"
                    : "尊享咨询折扣与专属特权";
        }
        return rights.stream()
                .map(item -> StringUtils.isNotBlank(item.getDescription()) ? item.getDescription() : item.getName())
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.joining("、"));
    }

    private UnifiedPayRequest buildPayRequest(VipOrder order, VipOrderCreateAndPayBo bo, String subject) {
        PayChannel payChannel = PayChannel.fromCode(bo.getChannel());
        String tradeType = StringUtils.isNotBlank(bo.getTradeType()) ? bo.getTradeType() : PayTradeType.H5.getCode();
        UnifiedPayRequest.UnifiedPayRequestBuilder builder = UnifiedPayRequest.builder()
                .orderNo(order.getOrderNo())
                .tradeType(tradeType)
                .amount(order.getAmount())
                .channel(bo.getChannel())
                .returnUrl(StringUtils.defaultString(bo.getRedirectUri()))
                .clientIp(PayChannelSupport.clientIp())
                .openId(bo.getOpenId())
                .notifyUrl(PayChannelSupport.notifyUrl(payChannel.getValue()))
                .subject(StringUtils.defaultIfBlank(subject, BusinessType.VIP.getDesc()));
        if (Objects.equals(payChannel, PayChannel.WX)) {
            builder.appId(PayChannelSupport.wxAppId(tradeType, bo.getWxScene()));
        }
        return builder.build();
    }
}
