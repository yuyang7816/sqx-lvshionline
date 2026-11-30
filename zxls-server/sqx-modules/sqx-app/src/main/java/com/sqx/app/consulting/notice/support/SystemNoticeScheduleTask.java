package com.sqx.app.consulting.notice.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.support.BizTimeoutConfigSupport;
import com.sqx.app.consulting.common.enums.CouponStatus;
import com.sqx.app.consulting.common.enums.OrderStatus;
import com.sqx.app.consulting.coupon.db.service.ICouponUserService;
import com.sqx.app.consulting.coupon.domain.entity.CouponUser;
import com.sqx.app.consulting.coupon.service.CouponBizService;
import com.sqx.app.consulting.indent.db.service.IIndentService;
import com.sqx.app.consulting.indent.domain.entity.Indent;
import com.sqx.app.consulting.notice.db.service.INoticeService;
import com.sqx.app.consulting.notice.domain.entity.Notice;
import com.sqx.app.consulting.notice.domain.enums.SystemNoticeEvent;
import com.sqx.app.vip.order.service.VipExpireService;
import com.sqx.system.db.service.ISysConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 系统通知定时任务：开聊提醒、待处理超时、会员/优惠券临期与到期
 */
@Slf4j
@Component
public class SystemNoticeScheduleTask {

    private static final int REMIND_BEFORE_MINUTES = 30;
    private static final int REMIND_WINDOW_MINUTES = 10;
    private static final int PENDING_TIMEOUT_HOURS = 2;

    @Resource
    private IIndentService iIndentService;
    @Resource
    private ICouponUserService iCouponUserService;
    @Resource
    private INoticeService iNoticeService;
    @Resource
    private SystemNoticePublisher systemNoticePublisher;
    @Resource
    private VipExpireService vipExpireService;
    @Resource
    private CouponBizService couponBizService;
    @Resource
    private ISysConfigService iSysConfigService;

    /** 每 5 分钟扫描一次 */
    @Scheduled(fixedDelay = 300_000, initialDelay = 60_000)
    public void scanReminders() {
        try {
            remindUpcomingAppointments();
            remindPendingTimeout();
            vipExpireService.remindExpireSoon();
            remindCouponExpireSoon();
        } catch (Exception e) {
            log.error("系统通知定时扫描异常", e);
        }
    }

    /** 每小时扫描会员/优惠券到期失效 */
    @Scheduled(cron = "0 5 * * * ?")
    public void scanExpiredStatuses() {
        try {
            vipExpireService.processExpired();
        } catch (Exception e) {
            log.error("会员到期失效扫描异常", e);
        }
        try {
            couponBizService.closeExpiredCoupons();
        } catch (Exception e) {
            log.error("优惠券到期失效扫描异常", e);
        }
    }

    private void remindUpcomingAppointments() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime from = now.plusMinutes(REMIND_BEFORE_MINUTES - REMIND_WINDOW_MINUTES / 2);
        LocalDateTime to = now.plusMinutes(REMIND_BEFORE_MINUTES + REMIND_WINDOW_MINUTES / 2);
        List<Indent> list = iIndentService.list(new LambdaQueryWrapper<Indent>()
                .eq(Indent::getOrderStatus, OrderStatus.PENDING_CONSULT.getCode())
                .isNotNull(Indent::getAppointTime)
                .ge(Indent::getAppointTime, from)
                .le(Indent::getAppointTime, to));
        for (Indent indent : list) {
            if (alreadySentToday(indent.getUserId(), SystemNoticeEvent.ORDER_REMIND_BEFORE_USER, indent.getId())) {
                continue;
            }
            systemNoticePublisher.notifyOrderRemind(indent);
        }
    }

    private void remindPendingTimeout() {
        LocalDateTime deadline = LocalDateTime.now().minusHours(PENDING_TIMEOUT_HOURS);
        List<Indent> list = iIndentService.list(new LambdaQueryWrapper<Indent>()
                .eq(Indent::getOrderStatus, OrderStatus.PENDING_CONSULT.getCode())
                .le(Indent::getPayTime, deadline)
                .last("LIMIT 200"));
        for (Indent indent : list) {
            if (alreadySentToday(null, SystemNoticeEvent.ORDER_TIMEOUT_PRACTITIONER, indent.getId())) {
                continue;
            }
            systemNoticePublisher.notifyOrderTimeout(indent);
        }
    }

    private void remindCouponExpireSoon() {
        LocalDateTime now = LocalDateTime.now();
        int soonDays = BizTimeoutConfigSupport.couponExpireSoonDays(iSysConfigService);
        LocalDateTime end = now.plusDays(soonDays);
        List<CouponUser> coupons = iCouponUserService.list(new LambdaQueryWrapper<CouponUser>()
                .eq(CouponUser::getStatus, CouponStatus.UNUSED.getCode())
                .isNotNull(CouponUser::getExpireTime)
                .gt(CouponUser::getExpireTime, now)
                .le(CouponUser::getExpireTime, end)
                .last("LIMIT 200"));
        for (CouponUser coupon : coupons) {
            if (alreadySentToday(coupon.getUserId(), SystemNoticeEvent.COUPON_EXPIRE_SOON_USER, coupon.getId())) {
                continue;
            }
            systemNoticePublisher.notifyCouponExpireSoon(coupon.getUserId(), coupon.getName(),
                    coupon.getExpireTime(), coupon.getId());
        }
    }

    private boolean alreadySentToday(Long userId, SystemNoticeEvent event, Long dataId) {
        LocalDateTime dayStart = LocalDateTime.now().toLocalDate().atStartOfDay();
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<Notice>()
                .eq(Notice::getEventCode, event.getCode())
                .eq(dataId != null, Notice::getDataId, dataId)
                .ge(Notice::getCreateTime, dayStart)
                .last("LIMIT 1");
        if (userId != null) {
            wrapper.eq(Notice::getUserId, userId);
        }
        return iNoticeService.count(wrapper) > 0;
    }
}
