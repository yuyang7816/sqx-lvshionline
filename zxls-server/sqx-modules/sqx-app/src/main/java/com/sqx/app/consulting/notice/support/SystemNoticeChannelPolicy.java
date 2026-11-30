package com.sqx.app.consulting.notice.support;

import com.sqx.app.base.notification.core.enums.NotificationChannel;
import com.sqx.app.consulting.notice.domain.enums.SystemNoticeEvent;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * 系统通知多通道路由（notice 已落库，此处配置额外通道）
 * <p>
 * CRITICAL / IMPORTANT: 站内信 + 小程序 + 个推<br>
 * NORMAL: 个推<br>
 * NOTICE_ONLY: 仅 notice
 */
public final class SystemNoticeChannelPolicy {

    public enum Level {
        /** 资金/安全/强时效：站内信 + 小程序 + 个推 */
        CRITICAL,
        /** 订单进度等：站内信 + 小程序 + 个推 */
        IMPORTANT,
        /** 营销/弱提醒：个推 */
        NORMAL,
        /** 仅 notice（如全员广播） */
        NOTICE_ONLY
    }

    private SystemNoticeChannelPolicy() {
    }

    public static Level levelOf(SystemNoticeEvent event) {
        if (event == null) {
            return Level.NOTICE_ONLY;
        }
        switch (event) {
            case ORDER_PAID_PRACTITIONER:
            case ORDER_REMIND_BEFORE_USER:
            case ORDER_REMIND_BEFORE_PRACTITIONER:
            case ORDER_TIMEOUT_PRACTITIONER:
            case REFUND_SUCCESS_USER:
            case WITHDRAW_SUCCESS:
            case WITHDRAW_REJECTED:
            case RECHARGE_SUCCESS_USER:
            case AUDIT_APPROVED_PRACTITIONER:
            case AUDIT_REJECTED_PRACTITIONER:
            case ACCOUNT_FROZEN_PRACTITIONER:
            case ACCOUNT_LOGIN_ABNORMAL:
            case ACCOUNT_PASSWORD_CHANGED:
                return Level.CRITICAL;

            case ORDER_PAID_USER:
            case ORDER_START_USER:
            case ORDER_START_PRACTITIONER:
            case ORDER_DONE_USER:
            case ORDER_DONE_PRACTITIONER:
            case ORDER_CANCEL_USER:
            case ORDER_CANCEL_PRACTITIONER:
            case REFUND_APPLIED_USER:
            case REFUND_FAILED_USER:
            case REFUND_NOTICE_PRACTITIONER:
            case SETTLEMENT_ARRIVED_PRACTITIONER:
            case WITHDRAW_SUBMITTED:
            case VIP_ACTIVATED_USER:
            case VIP_EXPIRED_USER:
            case VIP_EXPIRED_PRACTITIONER:
            case COMPLAINT_RESULT_BOTH:
            case COMPLAINT_RECEIVED_PRACTITIONER:
            case APPEAL_RESULT_PRACTITIONER:
            case REFERRAL_REWARD_USER:
                return Level.IMPORTANT;

            case ACCOUNT_REGISTERED:
            case VIP_EXPIRE_SOON_USER:
            case VIP_EXPIRE_SOON_PRACTITIONER:
            case COUPON_RECEIVED_USER:
            case COUPON_EXPIRE_SOON_USER:
            case COUPON_VOIDED_USER:
            case EVALUATE_RECEIVED_PRACTITIONER:
            case FANS_NEW_PRACTITIONER:
            case FANS_UNFOLLOW_PRACTITIONER:
            case FEEDBACK_REPLIED_USER:
                return Level.NORMAL;

            case SYSTEM_ANNOUNCEMENT:
            default:
                return Level.NOTICE_ONLY;
        }
    }

    /**
     * 额外通道（不含 notice 落库本身）
     */
    public static Set<NotificationChannel> extraChannels(SystemNoticeEvent event) {
        Level level = levelOf(event);
        switch (level) {
            case CRITICAL:
            case IMPORTANT:
                return EnumSet.of(NotificationChannel.INSTATION, NotificationChannel.MA, NotificationChannel.APP);
            case NORMAL:
                return EnumSet.of(NotificationChannel.APP);
            case NOTICE_ONLY:
            default:
                return Collections.emptySet();
        }
    }

    public static String[] extraChannelCodes(SystemNoticeEvent event) {
        Set<NotificationChannel> channels = extraChannels(event);
        if (channels.isEmpty()) {
            return new String[0];
        }
        return channels.stream().map(NotificationChannel::code).toArray(String[]::new);
    }

    public static boolean hasExtraChannels(SystemNoticeEvent event) {
        return !extraChannels(event).isEmpty();
    }

    /** 便于测试断言 */
    public static boolean uses(SystemNoticeEvent event, NotificationChannel channel) {
        return extraChannels(event).contains(channel);
    }

    public static boolean usesAny(SystemNoticeEvent event, NotificationChannel... channels) {
        Set<NotificationChannel> set = extraChannels(event);
        return Arrays.stream(channels).anyMatch(set::contains);
    }
}
