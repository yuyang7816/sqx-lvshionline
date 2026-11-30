package com.sqx.app.vip.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.support.BizTimeoutConfigSupport;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.user.enums.UserType;
import com.sqx.app.consulting.notice.db.service.INoticeService;
import com.sqx.app.consulting.notice.domain.entity.Notice;
import com.sqx.app.consulting.notice.domain.enums.SystemNoticeEvent;
import com.sqx.app.consulting.notice.support.SystemNoticePublisher;
import com.sqx.app.vip.order.service.VipExpireService;
import com.sqx.system.db.service.ISysConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * 用户端 / 律师端会员：临期提醒、到期失效
 */
@Slf4j
@Service
public class VipExpireServiceImpl implements VipExpireService {

    static final int BATCH_LIMIT = 200;

    @Resource
    private IUserService iUserService;
    @Resource
    private INoticeService iNoticeService;
    @Resource
    private SystemNoticePublisher systemNoticePublisher;
    @Resource
    private ISysConfigService iSysConfigService;

    @Override
    public void remindExpireSoon() {
        LocalDateTime now = LocalDateTime.now();
        int soonDays = BizTimeoutConfigSupport.vipExpireSoonDays(iSysConfigService);
        LocalDateTime end = now.plusDays(soonDays);
        remindUserExpireSoon(now, end);
        remindPractitionerExpireSoon(now, end);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int processExpired() {
        LocalDateTime now = LocalDateTime.now();
        int count = expireUserVip(now) + expirePractitionerVip(now);
        if (count > 0) {
            log.info("会员到期扫描：已处理 {} 条失效记录", count);
        }
        return count;
    }

    private void remindUserExpireSoon(LocalDateTime now, LocalDateTime end) {
        List<UserEntity> users = iUserService.list(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getIsVip, 1)
                .isNotNull(UserEntity::getVipExpireTime)
                .gt(UserEntity::getVipExpireTime, now)
                .le(UserEntity::getVipExpireTime, end)
                .last("LIMIT " + BATCH_LIMIT));
        for (UserEntity user : users) {
            if (alreadySentToday(user.getUserId(), SystemNoticeEvent.VIP_EXPIRE_SOON_USER, user.getUserId())) {
                continue;
            }
            systemNoticePublisher.notifyVipExpireSoon(user.getUserId(), "会员", user.getVipExpireTime());
        }
    }

    private void remindPractitionerExpireSoon(LocalDateTime now, LocalDateTime end) {
        List<UserEntity> users = iUserService.list(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getPractitionerIsVip, 1)
                .isNotNull(UserEntity::getPractitionerVipExpireTime)
                .gt(UserEntity::getPractitionerVipExpireTime, now)
                .le(UserEntity::getPractitionerVipExpireTime, end)
                .last("LIMIT " + BATCH_LIMIT));
        for (UserEntity user : users) {
            if (alreadySentToday(user.getUserId(), SystemNoticeEvent.VIP_EXPIRE_SOON_PRACTITIONER, user.getUserId())) {
                continue;
            }
            systemNoticePublisher.notifyVipExpireSoonPractitioner(user.getUserId(), "律师会员",
                    user.getPractitionerVipExpireTime());
        }
    }

    private int expireUserVip(LocalDateTime now) {
        List<UserEntity> users = iUserService.list(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getIsVip, 1)
                .isNotNull(UserEntity::getVipExpireTime)
                .le(UserEntity::getVipExpireTime, now)
                .last("LIMIT " + BATCH_LIMIT));
        int count = 0;
        for (UserEntity user : users) {
            UserEntity update = new UserEntity();
            update.setUserId(user.getUserId());
            update.setIsVip(0);
            if (Objects.equals(user.getUserType(), 2)) {
                update.setUserType(UserType.USER.getCode());
            }
            iUserService.updateById(update);
            systemNoticePublisher.notifyVipExpired(user.getUserId(), "会员", user.getVipExpireTime(), false);
            count++;
        }
        return count;
    }

    private int expirePractitionerVip(LocalDateTime now) {
        List<UserEntity> users = iUserService.list(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getPractitionerIsVip, 1)
                .isNotNull(UserEntity::getPractitionerVipExpireTime)
                .le(UserEntity::getPractitionerVipExpireTime, now)
                .last("LIMIT " + BATCH_LIMIT));
        int count = 0;
        for (UserEntity user : users) {
            UserEntity update = new UserEntity();
            update.setUserId(user.getUserId());
            update.setPractitionerIsVip(0);
            iUserService.updateById(update);
            systemNoticePublisher.notifyVipExpired(user.getUserId(), "律师会员", user.getPractitionerVipExpireTime(), true);
            count++;
        }
        return count;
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
