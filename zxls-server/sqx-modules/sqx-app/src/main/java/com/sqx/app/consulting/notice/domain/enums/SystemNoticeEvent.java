package com.sqx.app.consulting.notice.domain.enums;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统通知业务事件（落库 event_code，模板渲染 title/content）
 * <p>
 * 事件码保持细粒度；分类 {@link SystemNoticeCategory} 仅用于管理端筛选与展示，不改历史数据。
 */
public enum SystemNoticeEvent {

    ACCOUNT_REGISTERED("ACCOUNT_REGISTERED", "注册成功",
            "欢迎加入在线律师，账号注册成功，开启您的法律咨询之旅吧。",
            "/pages/index/index", SystemNoticeCategory.ACCOUNT),

    ORDER_PAID_USER("ORDER_PAID_USER", "下单成功",
            "您已成功预约律师「{counselorName}」，订单号 {orderNo}，请按时开始咨询。",
            "/package/order/order", SystemNoticeCategory.ORDER),
    ORDER_PAID_PRACTITIONER("ORDER_PAID_PRACTITIONER", "新订单提醒",
            "用户「{userName}」已下单，订单号 {orderNo}，请及时接单/开始咨询。",
            "/package/doctorOrder/list", SystemNoticeCategory.ORDER),
    ORDER_START_USER("ORDER_START_USER", "咨询已开始",
            "与「{counselorName}」的咨询已开始，订单号 {orderNo}。",
            "/package/order/order", SystemNoticeCategory.CONSULT),
    ORDER_START_PRACTITIONER("ORDER_START_PRACTITIONER", "咨询已开始",
            "与用户「{userName}」的咨询已开始，订单号 {orderNo}。",
            "/package/doctorOrder/list", SystemNoticeCategory.CONSULT),
    ORDER_DONE_USER("ORDER_DONE_USER", "订单已完成",
            "您与「{counselorName}」的咨询已完成，订单号 {orderNo}，欢迎评价本次服务。",
            "/package/evaluate/evaluate", SystemNoticeCategory.ORDER),
    ORDER_DONE_PRACTITIONER("ORDER_DONE_PRACTITIONER", "订单已完成",
            "与用户「{userName}」的订单已完成，订单号 {orderNo}。",
            "/package/doctorOrder/list", SystemNoticeCategory.ORDER),
    ORDER_CANCEL_USER("ORDER_CANCEL_USER", "订单已取消",
            "订单 {orderNo} 已取消。{reason}",
            "/package/order/order", SystemNoticeCategory.ORDER),
    ORDER_CANCEL_PRACTITIONER("ORDER_CANCEL_PRACTITIONER", "订单已取消",
            "订单 {orderNo} 已取消。{reason}",
            "/package/doctorOrder/list", SystemNoticeCategory.ORDER),
    ORDER_REMIND_BEFORE_USER("ORDER_REMIND_BEFORE_USER", "咨询即将开始",
            "您预约的咨询将于 {time} 开始，律师「{counselorName}」，请提前进入。",
            "/package/order/order", SystemNoticeCategory.CONSULT),
    ORDER_REMIND_BEFORE_PRACTITIONER("ORDER_REMIND_BEFORE_PRACTITIONER", "咨询即将开始",
            "与用户「{userName}」的咨询将于 {time} 开始，请做好准备。",
            "/package/doctorOrder/list", SystemNoticeCategory.CONSULT),
    ORDER_TIMEOUT_PRACTITIONER("ORDER_TIMEOUT_PRACTITIONER", "待处理订单提醒",
            "订单 {orderNo} 仍待处理，请尽快接单/回复，以免影响用户体验。",
            "/package/doctorOrder/list", SystemNoticeCategory.CONSULT),

    REFUND_APPLIED_USER("REFUND_APPLIED_USER", "退款申请已提交",
            "订单 {orderNo} 退款申请已提交，金额 ¥{amount}，请耐心等待审核。",
            "/package/order/order", SystemNoticeCategory.ORDER),
    REFUND_SUCCESS_USER("REFUND_SUCCESS_USER", "退款成功",
            "订单 {orderNo} 已退款 ¥{amount}，请留意到账。",
            "/package/order/order", SystemNoticeCategory.ORDER),
    REFUND_FAILED_USER("REFUND_FAILED_USER", "退款未通过",
            "订单 {orderNo} 退款未通过，原因：{reason}。",
            "/package/order/order", SystemNoticeCategory.ORDER),
    REFUND_NOTICE_PRACTITIONER("REFUND_NOTICE_PRACTITIONER", "订单退款通知",
            "订单 {orderNo} 发生退款，金额 ¥{amount}。",
            "/package/doctorOrder/list", SystemNoticeCategory.ORDER),

    SETTLEMENT_ARRIVED_PRACTITIONER("SETTLEMENT_ARRIVED_PRACTITIONER", "收益到账",
            "订单 {orderNo} 结算完成，到账 ¥{amount}，可在收益钱包查看。",
            "/package/wallet/income", SystemNoticeCategory.WALLET),

    WITHDRAW_SUBMITTED("WITHDRAW_SUBMITTED", "提现申请已提交",
            "提现 ¥{amount} 已提交，正在审核中。",
            "/package/wallet/withdraw", SystemNoticeCategory.WALLET),
    WITHDRAW_SUCCESS("WITHDRAW_SUCCESS", "提现成功",
            "提现 ¥{amount} 已到账，请注意查收。",
            "/package/wallet/withdraw", SystemNoticeCategory.WALLET),
    WITHDRAW_REJECTED("WITHDRAW_REJECTED", "提现失败",
            "提现 ¥{amount} 未通过审核，原因：{reason}，金额已退回钱包。",
            "/package/wallet/withdraw", SystemNoticeCategory.WALLET),

    RECHARGE_SUCCESS_USER("RECHARGE_SUCCESS_USER", "充值成功",
            "零钱充值成功，到账 ¥{amount}。",
            "/package/wallet/balance", SystemNoticeCategory.WALLET),

    VIP_ACTIVATED_USER("VIP_ACTIVATED_USER", "会员开通成功",
            "您已成功开通「{vipName}」，有效期至 {expireDate}。",
            "/package/vip/vip", SystemNoticeCategory.VIP),
    VIP_EXPIRE_SOON_USER("VIP_EXPIRE_SOON_USER", "会员即将到期",
            "您的「{vipName}」将于 {expireDate} 到期，续费可继续享受权益。",
            "/package/vip/vip", SystemNoticeCategory.VIP),
    VIP_EXPIRE_SOON_PRACTITIONER("VIP_EXPIRE_SOON_PRACTITIONER", "律师会员即将到期",
            "您的「{vipName}」将于 {expireDate} 到期，续费可继续享受曝光与审核优先等权益。",
            "/package/vip/vip?audience=practitioner", SystemNoticeCategory.VIP),
    VIP_EXPIRED_USER("VIP_EXPIRED_USER", "会员已到期",
            "您的「{vipName}」已于 {expireDate} 到期，续费后可恢复权益。",
            "/package/vip/vip", SystemNoticeCategory.VIP),
    VIP_EXPIRED_PRACTITIONER("VIP_EXPIRED_PRACTITIONER", "律师会员已到期",
            "您的「{vipName}」已于 {expireDate} 到期，续费后可恢复相关权益。",
            "/package/vip/vip?audience=practitioner", SystemNoticeCategory.VIP),

    COUPON_RECEIVED_USER("COUPON_RECEIVED_USER", "优惠券到账",
            "您已领取优惠券「{couponName}」，请在有效期内使用。",
            "/package/coupon/couponList", SystemNoticeCategory.COUPON),
    COUPON_EXPIRE_SOON_USER("COUPON_EXPIRE_SOON_USER", "优惠券即将过期",
            "优惠券「{couponName}」将于 {expireDate} 过期，请尽快使用。",
            "/package/coupon/couponList", SystemNoticeCategory.COUPON),
    COUPON_VOIDED_USER("COUPON_VOIDED_USER", "优惠券已作废",
            "优惠券「{couponName}」已被作废{reason}，无法继续使用。",
            "/package/coupon/couponList?tab=voided", SystemNoticeCategory.COUPON),

    AUDIT_APPROVED_PRACTITIONER("AUDIT_APPROVED_PRACTITIONER", "入驻审核通过",
            "恭喜，您的律师入驻申请已通过，可以开始接单。",
            "/pages/my/my", SystemNoticeCategory.AUDIT),
    AUDIT_REJECTED_PRACTITIONER("AUDIT_REJECTED_PRACTITIONER", "入驻审核未通过",
            "您的入驻申请未通过，原因：{reason}，请修改后重新提交。",
            "/pages/my/my", SystemNoticeCategory.AUDIT),

    EVALUATE_RECEIVED_PRACTITIONER("EVALUATE_RECEIVED_PRACTITIONER", "收到新评价",
            "用户对订单 {orderNo} 发表了评价，可在评价列表查看。",
            "/package/doctorEvaluate/list", SystemNoticeCategory.OTHER),

    ACCOUNT_PASSWORD_CHANGED("ACCOUNT_PASSWORD_CHANGED", "密码已修改",
            "您的登录密码已修改成功。如非本人操作请立即联系客服。",
            "/package/setting/setting", SystemNoticeCategory.ACCOUNT),
    ACCOUNT_LOGIN_ABNORMAL("ACCOUNT_LOGIN_ABNORMAL", "异常登录提醒",
            "检测到账号于 {time} 在新设备登录，如非本人操作请尽快修改密码。",
            "/package/setting/setting", SystemNoticeCategory.ACCOUNT),
    ACCOUNT_FROZEN_PRACTITIONER("ACCOUNT_FROZEN_PRACTITIONER", "账号状态变更",
            "您的账号已被限制接单，原因：{reason}。",
            "/pages/my/my", SystemNoticeCategory.ACCOUNT),

    FEEDBACK_REPLIED_USER("FEEDBACK_REPLIED_USER", "反馈已回复",
            "您提交的意见反馈已有处理结果，请查看详情。",
            "/my/feedback/feedback", SystemNoticeCategory.FEEDBACK),
    COMPLAINT_RESULT_BOTH("COMPLAINT_RESULT_BOTH", "投诉处理结果",
            "关于{targetDesc}的投诉已处理完成：{reason}",
            "/pages/msg/noticeList", SystemNoticeCategory.FEEDBACK),
    COMPLAINT_RECEIVED_PRACTITIONER("COMPLAINT_RECEIVED_PRACTITIONER", "收到投诉",
            "您收到一条新投诉（{reason}），可在申诉中心查看并申诉。",
            "/package/tools/appeal", SystemNoticeCategory.FEEDBACK),
    APPEAL_RESULT_PRACTITIONER("APPEAL_RESULT_PRACTITIONER", "申诉处理结果",
            "您的申诉已处理：{reason}",
            "/package/tools/appeal", SystemNoticeCategory.FEEDBACK),
    SYSTEM_ANNOUNCEMENT("SYSTEM_ANNOUNCEMENT", "系统公告",
            "{content}",
            "/pages/msg/noticeList", SystemNoticeCategory.SYSTEM),
    REFERRAL_REWARD_USER("REFERRAL_REWARD_USER", "邀请奖励到账",
            "邀请奖励 ¥{amount} 已到账。",
            "/package/wallet/balance", SystemNoticeCategory.OTHER),
    FANS_NEW_PRACTITIONER("FANS_NEW_PRACTITIONER", "新增粉丝",
            "用户「{userName}」关注了您。",
            "/package/fans/fansList", SystemNoticeCategory.FANS),
    FANS_UNFOLLOW_PRACTITIONER("FANS_UNFOLLOW_PRACTITIONER", "取消关注",
            "用户「{userName}」取消关注了您。",
            "/package/fans/fansList", SystemNoticeCategory.FANS),
    ;

    private final String code;
    private final String title;
    private final String contentTemplate;
    private final String defaultUrl;
    private final SystemNoticeCategory category;

    SystemNoticeEvent(String code, String title, String contentTemplate, String defaultUrl,
                      SystemNoticeCategory category) {
        this.code = code;
        this.title = title;
        this.contentTemplate = contentTemplate;
        this.defaultUrl = defaultUrl;
        this.category = category;
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public String getContentTemplate() {
        return contentTemplate;
    }

    public String getDefaultUrl() {
        return defaultUrl;
    }

    public SystemNoticeCategory getCategory() {
        return category;
    }

    /**
     * 通知归属端：按事件码后缀判定；无明确后缀的账号/提现/公告类两端可见。
     */
    public SystemNoticeAudience getAudience() {
        if (code.endsWith("_PRACTITIONER")) {
            return SystemNoticeAudience.PRACTITIONER;
        }
        if (code.endsWith("_USER")) {
            return SystemNoticeAudience.USER;
        }
        if (code.endsWith("_BOTH") || this == SYSTEM_ANNOUNCEMENT) {
            return SystemNoticeAudience.BOTH;
        }
        // WITHDRAW_*、ACCOUNT_*（无后缀）等账号资金类：两端都展示
        return SystemNoticeAudience.BOTH;
    }

    public static SystemNoticeEvent fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (SystemNoticeEvent item : values()) {
            if (item.code.equals(code)) {
                return item;
            }
        }
        return null;
    }

    public static List<String> codesOfCategory(SystemNoticeCategory category) {
        if (category == null) {
            return Collections.emptyList();
        }
        return Arrays.stream(values())
                .filter(item -> item.category == category)
                .map(SystemNoticeEvent::getCode)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * 指定端可见的事件码（含 BOTH）；audience 为空时返回全部。
     */
    public static List<String> codesOfAudience(SystemNoticeAudience audience) {
        if (audience == null || audience == SystemNoticeAudience.BOTH) {
            return Arrays.stream(values())
                    .map(SystemNoticeEvent::getCode)
                    .collect(Collectors.toCollection(ArrayList::new));
        }
        return Arrays.stream(values())
                .filter(item -> item.getAudience() == audience || item.getAudience() == SystemNoticeAudience.BOTH)
                .map(SystemNoticeEvent::getCode)
                .collect(Collectors.toCollection(ArrayList::new));
    }
}
