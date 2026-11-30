package com.sqx.app.consulting.notice.support;

import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.consulting.indent.domain.entity.Indent;
import com.sqx.app.consulting.notice.domain.enums.SystemNoticeEvent;
import com.sqx.app.consulting.notice.service.NoticeBizService;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 系统通知门面：解析姓名/金额并发送
 */
@Component
public class SystemNoticePublisher {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Resource
    private NoticeBizService noticeBizService;
    @Resource
    private IPractitionerService iPractitionerService;
    @Resource
    private IUserService iUserService;

    public void send(Long userId, SystemNoticeEvent event, Map<String, String> vars, Long dataId) {
        noticeBizService.send(userId, event, vars, dataId);
    }

    public void broadcast(String title, String content, Long dataId, String url) {
        noticeBizService.broadcast(SystemNoticeEvent.SYSTEM_ANNOUNCEMENT, title, content, dataId, url);
    }

    public void notifyRegistered(Long userId) {
        noticeBizService.send(userId, SystemNoticeEvent.ACCOUNT_REGISTERED, null, userId);
    }

    public void notifyOrderPaid(Indent indent) {
        if (indent == null) {
            return;
        }
        Map<String, String> vars = orderVars(indent);
        noticeBizService.send(indent.getUserId(), SystemNoticeEvent.ORDER_PAID_USER, vars, indent.getId());
        Long practitionerUserId = resolvePractitionerUserId(indent.getPractitionerId());
        if (practitionerUserId != null) {
            noticeBizService.send(practitionerUserId, SystemNoticeEvent.ORDER_PAID_PRACTITIONER, vars, indent.getId());
        }
    }

    public void notifyOrderStart(Indent indent) {
        if (indent == null) {
            return;
        }
        Map<String, String> vars = orderVars(indent);
        noticeBizService.send(indent.getUserId(), SystemNoticeEvent.ORDER_START_USER, vars, indent.getId());
        Long practitionerUserId = resolvePractitionerUserId(indent.getPractitionerId());
        if (practitionerUserId != null) {
            noticeBizService.send(practitionerUserId, SystemNoticeEvent.ORDER_START_PRACTITIONER, vars, indent.getId());
        }
    }

    public void notifyOrderDone(Indent indent) {
        if (indent == null) {
            return;
        }
        Map<String, String> vars = orderVars(indent);
        noticeBizService.send(indent.getUserId(), SystemNoticeEvent.ORDER_DONE_USER, vars, indent.getId());
        Long practitionerUserId = resolvePractitionerUserId(indent.getPractitionerId());
        if (practitionerUserId != null) {
            noticeBizService.send(practitionerUserId, SystemNoticeEvent.ORDER_DONE_PRACTITIONER, vars, indent.getId());
        }
    }

    public void notifyOrderCancel(Indent indent, String reason) {
        if (indent == null) {
            return;
        }
        Map<String, String> vars = orderVars(indent);
        vars.put("reason", formatReason(reason));
        noticeBizService.send(indent.getUserId(), SystemNoticeEvent.ORDER_CANCEL_USER, vars, indent.getId());
        Long practitionerUserId = resolvePractitionerUserId(indent.getPractitionerId());
        if (practitionerUserId != null) {
            noticeBizService.send(practitionerUserId, SystemNoticeEvent.ORDER_CANCEL_PRACTITIONER, vars, indent.getId());
        }
    }

    public void notifyOrderRemind(Indent indent) {
        if (indent == null) {
            return;
        }
        Map<String, String> vars = orderVars(indent);
        vars.put("time", formatTime(indent.getAppointTime()));
        noticeBizService.send(indent.getUserId(), SystemNoticeEvent.ORDER_REMIND_BEFORE_USER, vars, indent.getId());
        Long practitionerUserId = resolvePractitionerUserId(indent.getPractitionerId());
        if (practitionerUserId != null) {
            noticeBizService.send(practitionerUserId, SystemNoticeEvent.ORDER_REMIND_BEFORE_PRACTITIONER, vars, indent.getId());
        }
    }

    public void notifyOrderTimeout(Indent indent) {
        if (indent == null) {
            return;
        }
        Long practitionerUserId = resolvePractitionerUserId(indent.getPractitionerId());
        if (practitionerUserId == null) {
            return;
        }
        noticeBizService.send(practitionerUserId, SystemNoticeEvent.ORDER_TIMEOUT_PRACTITIONER,
                orderVars(indent), indent.getId());
    }

    public void notifyRefundApplied(Indent indent) {
        if (indent == null) {
            return;
        }
        Map<String, String> vars = orderVars(indent);
        vars.put("amount", formatAmount(indent.getPayAmount()));
        noticeBizService.send(indent.getUserId(), SystemNoticeEvent.REFUND_APPLIED_USER, vars, indent.getId());
    }

    public void notifyRefundSuccess(Indent indent) {
        if (indent == null) {
            return;
        }
        Map<String, String> vars = orderVars(indent);
        vars.put("amount", formatAmount(indent.getPayAmount()));
        noticeBizService.send(indent.getUserId(), SystemNoticeEvent.REFUND_SUCCESS_USER, vars, indent.getId());
        Long practitionerUserId = resolvePractitionerUserId(indent.getPractitionerId());
        if (practitionerUserId != null) {
            noticeBizService.send(practitionerUserId, SystemNoticeEvent.REFUND_NOTICE_PRACTITIONER, vars, indent.getId());
        }
    }

    public void notifyRefundFailed(Indent indent, String reason) {
        if (indent == null) {
            return;
        }
        Map<String, String> vars = orderVars(indent);
        vars.put("reason", StringUtils.defaultIfBlank(reason, "审核未通过"));
        noticeBizService.send(indent.getUserId(), SystemNoticeEvent.REFUND_FAILED_USER, vars, indent.getId());
    }

    public void notifySettlement(Long practitionerUserId, String orderNo, BigDecimal amount, Long orderId) {
        if (practitionerUserId == null) {
            return;
        }
        Map<String, String> vars = new HashMap<>();
        vars.put("orderNo", StringUtils.defaultString(orderNo));
        vars.put("amount", formatAmount(amount));
        noticeBizService.send(practitionerUserId, SystemNoticeEvent.SETTLEMENT_ARRIVED_PRACTITIONER, vars, orderId);
    }

    public void notifyWithdrawSubmitted(Long userId, BigDecimal amount, Long withdrawId) {
        Map<String, String> vars = amountVars(amount);
        noticeBizService.send(userId, SystemNoticeEvent.WITHDRAW_SUBMITTED, vars, withdrawId);
    }

    public void notifyWithdrawSuccess(Long userId, BigDecimal amount, Long withdrawId) {
        noticeBizService.send(userId, SystemNoticeEvent.WITHDRAW_SUCCESS, amountVars(amount), withdrawId);
    }

    public void notifyWithdrawRejected(Long userId, BigDecimal amount, String reason, Long withdrawId) {
        Map<String, String> vars = amountVars(amount);
        vars.put("reason", StringUtils.defaultIfBlank(reason, "审核未通过"));
        noticeBizService.send(userId, SystemNoticeEvent.WITHDRAW_REJECTED, vars, withdrawId);
    }

    public void notifyRechargeSuccess(Long userId, BigDecimal amount, Long dataId) {
        noticeBizService.send(userId, SystemNoticeEvent.RECHARGE_SUCCESS_USER, amountVars(amount), dataId);
    }

    public void notifyVipActivated(Long userId, String vipName, LocalDateTime expireTime, Long orderId) {
        Map<String, String> vars = new HashMap<>();
        vars.put("vipName", StringUtils.defaultIfBlank(vipName, "会员"));
        vars.put("expireDate", formatDate(expireTime));
        noticeBizService.send(userId, SystemNoticeEvent.VIP_ACTIVATED_USER, vars, orderId);
    }

    public void notifyVipExpireSoon(Long userId, String vipName, LocalDateTime expireTime) {
        Map<String, String> vars = new HashMap<>();
        vars.put("vipName", StringUtils.defaultIfBlank(vipName, "会员"));
        vars.put("expireDate", formatDate(expireTime));
        noticeBizService.send(userId, SystemNoticeEvent.VIP_EXPIRE_SOON_USER, vars, userId);
    }

    public void notifyVipExpireSoonPractitioner(Long userId, String vipName, LocalDateTime expireTime) {
        Map<String, String> vars = new HashMap<>();
        vars.put("vipName", StringUtils.defaultIfBlank(vipName, "律师会员"));
        vars.put("expireDate", formatDate(expireTime));
        noticeBizService.send(userId, SystemNoticeEvent.VIP_EXPIRE_SOON_PRACTITIONER, vars, userId);
    }

    public void notifyVipExpired(Long userId, String vipName, LocalDateTime expireTime, boolean practitioner) {
        Map<String, String> vars = new HashMap<>();
        vars.put("vipName", StringUtils.defaultIfBlank(vipName, practitioner ? "律师会员" : "会员"));
        vars.put("expireDate", formatDate(expireTime));
        SystemNoticeEvent event = practitioner ? SystemNoticeEvent.VIP_EXPIRED_PRACTITIONER : SystemNoticeEvent.VIP_EXPIRED_USER;
        noticeBizService.send(userId, event, vars, userId);
    }

    public void notifyCouponReceived(Long userId, String couponName, Long couponId) {
        Map<String, String> vars = new HashMap<>();
        vars.put("couponName", StringUtils.defaultIfBlank(couponName, "优惠券"));
        noticeBizService.send(userId, SystemNoticeEvent.COUPON_RECEIVED_USER, vars, couponId);
    }

    public void notifyCouponExpireSoon(Long userId, String couponName, LocalDateTime expireTime, Long couponId) {
        Map<String, String> vars = new HashMap<>();
        vars.put("couponName", StringUtils.defaultIfBlank(couponName, "优惠券"));
        vars.put("expireDate", formatDate(expireTime));
        noticeBizService.send(userId, SystemNoticeEvent.COUPON_EXPIRE_SOON_USER, vars, couponId);
    }

    public void notifyCouponVoided(Long userId, String couponName, String reason, Long couponId) {
        Map<String, String> vars = new HashMap<>();
        vars.put("couponName", StringUtils.defaultIfBlank(couponName, "优惠券"));
        String remark = StringUtils.trimToNull(reason);
        vars.put("reason", remark == null ? "" : "，原因：" + remark);
        noticeBizService.send(userId, SystemNoticeEvent.COUPON_VOIDED_USER, vars, couponId);
    }

    public void notifyAuditApproved(Long practitionerUserId) {
        noticeBizService.send(practitionerUserId, SystemNoticeEvent.AUDIT_APPROVED_PRACTITIONER, null, practitionerUserId);
    }

    public void notifyAuditRejected(Long practitionerUserId, String reason) {
        Map<String, String> vars = new HashMap<>();
        vars.put("reason", StringUtils.defaultIfBlank(reason, "资料不符合要求"));
        noticeBizService.send(practitionerUserId, SystemNoticeEvent.AUDIT_REJECTED_PRACTITIONER, vars, practitionerUserId);
    }

    public void notifyEvaluateReceived(Indent indent) {
        if (indent == null) {
            return;
        }
        Long practitionerUserId = resolvePractitionerUserId(indent.getPractitionerId());
        if (practitionerUserId == null) {
            return;
        }
        noticeBizService.send(practitionerUserId, SystemNoticeEvent.EVALUATE_RECEIVED_PRACTITIONER,
                orderVars(indent), indent.getId());
    }

    public void notifyPasswordChanged(Long userId) {
        noticeBizService.send(userId, SystemNoticeEvent.ACCOUNT_PASSWORD_CHANGED, null, userId);
    }

    public void notifyLoginAbnormal(Long userId, LocalDateTime time) {
        Map<String, String> vars = new HashMap<>();
        vars.put("time", formatTime(time));
        noticeBizService.send(userId, SystemNoticeEvent.ACCOUNT_LOGIN_ABNORMAL, vars, userId);
    }

    public void notifyPractitionerFrozen(Long practitionerUserId, String reason) {
        Map<String, String> vars = new HashMap<>();
        vars.put("reason", StringUtils.defaultIfBlank(reason, "平台风控限制"));
        noticeBizService.send(practitionerUserId, SystemNoticeEvent.ACCOUNT_FROZEN_PRACTITIONER, vars, practitionerUserId);
    }

    public void notifyFeedbackReplied(Long userId, Long feedbackId) {
        noticeBizService.send(userId, SystemNoticeEvent.FEEDBACK_REPLIED_USER, null, feedbackId);
    }

    public void notifyComplaintResult(Long userId, String targetDesc, String reason, Long reportId) {
        Map<String, String> vars = new HashMap<>();
        vars.put("targetDesc", StringUtils.defaultIfBlank(targetDesc, "相关投诉"));
        vars.put("reason", StringUtils.defaultIfBlank(reason, "已处理"));
        noticeBizService.send(userId, SystemNoticeEvent.COMPLAINT_RESULT_BOTH, vars, reportId);
    }

    public void notifyComplaintReceived(Long practitionerUserId, String reason, Long reportId) {
        if (practitionerUserId == null) {
            return;
        }
        Map<String, String> vars = new HashMap<>();
        vars.put("reason", StringUtils.defaultIfBlank(reason, "用户投诉"));
        noticeBizService.send(practitionerUserId, SystemNoticeEvent.COMPLAINT_RECEIVED_PRACTITIONER, vars, reportId);
    }

    public void notifyAppealResult(Long practitionerUserId, String reason, Long reportId) {
        if (practitionerUserId == null) {
            return;
        }
        Map<String, String> vars = new HashMap<>();
        vars.put("reason", StringUtils.defaultIfBlank(reason, "已处理"));
        noticeBizService.send(practitionerUserId, SystemNoticeEvent.APPEAL_RESULT_PRACTITIONER, vars, reportId);
    }

    public void notifyReferralReward(Long userId, BigDecimal amount, Long orderId) {
        noticeBizService.send(userId, SystemNoticeEvent.REFERRAL_REWARD_USER, amountVars(amount), orderId);
    }

    public void notifyFansChanged(Long practitionerUserId, Long followerUserId, boolean followed) {
        Map<String, String> vars = new HashMap<>();
        vars.put("userName", resolveUserName(followerUserId));
        SystemNoticeEvent event = followed
                ? SystemNoticeEvent.FANS_NEW_PRACTITIONER
                : SystemNoticeEvent.FANS_UNFOLLOW_PRACTITIONER;
        noticeBizService.upsert(practitionerUserId, event, vars, followerUserId,
                SystemNoticeEvent.FANS_NEW_PRACTITIONER, SystemNoticeEvent.FANS_UNFOLLOW_PRACTITIONER);
    }

    public Long resolvePractitionerUserId(Long practitionerId) {
        if (practitionerId == null) {
            return null;
        }
        Practitioner practitioner = iPractitionerService.getById(practitionerId);
        return practitioner == null ? null : practitioner.getUserId();
    }

    private Map<String, String> orderVars(Indent indent) {
        Map<String, String> vars = new HashMap<>();
        vars.put("orderNo", StringUtils.defaultString(indent.getOrderNo()));
        vars.put("counselorName", resolveCounselorName(indent.getPractitionerId()));
        vars.put("userName", resolveUserName(indent.getUserId()));
        vars.put("amount", formatAmount(indent.getPayAmount()));
        return vars;
    }

    private Map<String, String> amountVars(BigDecimal amount) {
        Map<String, String> vars = new HashMap<>();
        vars.put("amount", formatAmount(amount));
        return vars;
    }

    private String resolveCounselorName(Long practitionerId) {
        if (practitionerId == null) {
            return "律师";
        }
        Practitioner practitioner = iPractitionerService.getById(practitionerId);
        if (practitioner == null || StringUtils.isBlank(practitioner.getName())) {
            return "律师";
        }
        return practitioner.getName();
    }

    private String resolveUserName(Long userId) {
        if (userId == null) {
            return "用户";
        }
        UserEntity user = iUserService.getById(userId);
        if (user == null) {
            return "用户";
        }
        if (StringUtils.isNotBlank(user.getUserName())) {
            return user.getUserName();
        }
        if (StringUtils.isNotBlank(user.getPhone()) && user.getPhone().length() >= 4) {
            return "用户" + user.getPhone().substring(user.getPhone().length() - 4);
        }
        return "用户";
    }

    private static String formatAmount(BigDecimal amount) {
        if (amount == null) {
            return "0.00";
        }
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static String formatTime(LocalDateTime time) {
        return time == null ? "" : TIME_FMT.format(time);
    }

    private static String formatDate(LocalDateTime time) {
        return time == null ? "" : DATE_FMT.format(time);
    }

    private static String formatReason(String reason) {
        if (StringUtils.isBlank(reason)) {
            return "";
        }
        return "原因：" + reason.trim();
    }
}
