package com.sqx.app.consulting.notice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.consulting.notice.db.service.INoticeService;
import com.sqx.app.consulting.notice.domain.bo.NoticePageBo;
import com.sqx.app.consulting.notice.domain.bo.NoticeReadBo;
import com.sqx.app.consulting.notice.domain.entity.Notice;
import com.sqx.app.consulting.notice.domain.enums.SystemNoticeAudience;
import com.sqx.app.consulting.notice.domain.enums.SystemNoticeEvent;
import com.sqx.app.consulting.notice.domain.vo.NoticeVo;
import com.sqx.app.consulting.notice.service.NoticeBizService;
import com.sqx.app.consulting.notice.support.SystemNoticeMultiChannelDispatcher;
import com.sqx.app.consulting.notice.support.SystemNoticeTemplate;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 系统通知业务实现
 */
@Slf4j
@Service
public class NoticeBizServiceImpl implements NoticeBizService {

    private static final String DEFAULT_TYPE = "系统通知";
    private static final int READ = 1;
    private static final int UNREAD = 0;
    private static final long BROADCAST_USER_ID = 0L;

    @Resource
    private INoticeService iNoticeService;
    @Resource
    private SystemNoticeMultiChannelDispatcher multiChannelDispatcher;

    @Override
    public IPage<NoticeVo> page(NoticePageBo bo, Long userId) {
        Page<Notice> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        String type = StringUtils.isNotBlank(bo.getType()) ? bo.getType() : DEFAULT_TYPE;
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<Notice>()
                .in(Notice::getUserId, userId, BROADCAST_USER_ID)
                .eq(Notice::getType, type)
                .orderByDesc(Notice::getCreateTime);
        applyAudienceFilter(wrapper, bo.getAudience());
        IPage<Notice> entityPage = iNoticeService.page(page, wrapper);
        return PageUtil.copyPage(entityPage, entityPage.getRecords().stream()
                .map(this::toVo)
                .collect(Collectors.toCollection(ArrayList::new)));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void read(NoticeReadBo bo, Long userId) {
        if (Objects.isNull(bo)) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        if (Boolean.TRUE.equals(bo.getAll())) {
            LambdaUpdateWrapper<Notice> update = new LambdaUpdateWrapper<Notice>()
                    .in(Notice::getUserId, userId, BROADCAST_USER_ID)
                    .eq(Notice::getIsRead, UNREAD)
                    .set(Notice::getIsRead, READ);
            applyAudienceFilter(update, bo.getAudience());
            iNoticeService.update(update);
            return;
        }
        if (Objects.isNull(bo.getId())) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        Notice notice = iNoticeService.getById(bo.getId());
        if (Objects.isNull(notice) || !isVisibleToUser(notice, userId)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        Notice update = new Notice();
        update.setId(notice.getId());
        update.setIsRead(READ);
        iNoticeService.updateById(update);
    }

    @Override
    public long unreadCount(Long userId) {
        return unreadCount(userId, null);
    }

    @Override
    public long unreadCount(Long userId, String audience) {
        if (userId == null) {
            return 0L;
        }
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<Notice>()
                .in(Notice::getUserId, userId, BROADCAST_USER_ID)
                .eq(Notice::getIsRead, UNREAD);
        applyAudienceFilter(wrapper, audience);
        return iNoticeService.count(wrapper);
    }

    @Override
    public void send(Long userId, SystemNoticeEvent event, Map<String, String> vars, Long dataId) {
        send(userId, event, vars, dataId, null);
    }

    @Override
    public void send(Long userId, SystemNoticeEvent event, Map<String, String> vars, Long dataId, String url) {
        persist(userId, event, vars, dataId, url, false, event);
    }

    @Override
    public void upsert(Long userId, SystemNoticeEvent event, Map<String, String> vars, Long dataId,
                       SystemNoticeEvent... mergeEvents) {
        persist(userId, event, vars, dataId, null, true, mergeEvents);
    }

    @Override
    public void broadcast(SystemNoticeEvent event, String title, String content, Long dataId, String url) {
        if (event == null) {
            return;
        }
        try {
            Notice notice = new Notice();
            notice.setUserId(BROADCAST_USER_ID);
            notice.setType(DEFAULT_TYPE);
            notice.setEventCode(event.getCode());
            notice.setTitle(StringUtils.defaultIfBlank(title, event.getTitle()));
            notice.setContent(StringUtils.defaultString(content));
            notice.setDataId(dataId);
            notice.setUrl(StringUtils.defaultIfBlank(url, event.getDefaultUrl()));
            notice.setIsRead(UNREAD);
            iNoticeService.save(notice);
        } catch (Exception e) {
            log.warn("广播系统通知失败 event={}", event.getCode(), e);
        }
    }

    private void persist(Long userId, SystemNoticeEvent event, Map<String, String> vars, Long dataId,
                         String url, boolean upsert, SystemNoticeEvent... mergeEvents) {
        if (userId == null || event == null) {
            return;
        }
        try {
            String title = event.getTitle();
            String content = SystemNoticeTemplate.render(event.getContentTemplate(), vars);
            String jumpUrl = StringUtils.defaultIfBlank(url, event.getDefaultUrl());
            if (upsert && dataId != null) {
                Notice existing = findMergeTarget(userId, dataId, event, mergeEvents);
                if (existing != null) {
                    LocalDateTime now = LocalDateTime.now();
                    iNoticeService.update(new LambdaUpdateWrapper<Notice>()
                            .eq(Notice::getId, existing.getId())
                            .set(Notice::getEventCode, event.getCode())
                            .set(Notice::getTitle, title)
                            .set(Notice::getContent, content)
                            .set(Notice::getUrl, jumpUrl)
                            .set(Notice::getIsRead, UNREAD)
                            .set(Notice::getCreateTime, now)
                            .set(Notice::getUpdateTime, now));
                    multiChannelDispatcher.dispatch(userId, event, title, content, dataId, jumpUrl);
                    return;
                }
            }
            Notice notice = new Notice();
            notice.setUserId(userId);
            notice.setType(DEFAULT_TYPE);
            notice.setEventCode(event.getCode());
            notice.setTitle(title);
            notice.setContent(content);
            notice.setDataId(dataId);
            notice.setUrl(jumpUrl);
            notice.setIsRead(UNREAD);
            iNoticeService.save(notice);
            multiChannelDispatcher.dispatch(userId, event, title, content, dataId, jumpUrl);
        } catch (Exception e) {
            log.warn("发送系统通知失败 userId={} event={}", userId, event.getCode(), e);
        }
    }

    private Notice findMergeTarget(Long userId, Long dataId, SystemNoticeEvent event,
                                   SystemNoticeEvent... mergeEvents) {
        List<String> codes = new ArrayList<>();
        codes.add(event.getCode());
        if (mergeEvents != null) {
            Arrays.stream(mergeEvents)
                    .filter(Objects::nonNull)
                    .map(SystemNoticeEvent::getCode)
                    .forEach(codes::add);
        }
        return iNoticeService.getOne(new LambdaQueryWrapper<Notice>()
                .eq(Notice::getUserId, userId)
                .eq(Notice::getDataId, dataId)
                .in(Notice::getEventCode, codes)
                .orderByDesc(Notice::getId)
                .last("LIMIT 1"));
    }

    private boolean isVisibleToUser(Notice notice, Long userId) {
        return Objects.equals(notice.getUserId(), userId)
                || Objects.equals(notice.getUserId(), BROADCAST_USER_ID);
    }

    /**
     * 按受众过滤事件码；无 event_code 的历史数据两端可见。
     */
    private void applyAudienceFilter(LambdaQueryWrapper<Notice> wrapper, String audienceParam) {
        SystemNoticeAudience audience = SystemNoticeAudience.fromParam(audienceParam);
        if (audience == null || audience == SystemNoticeAudience.BOTH) {
            return;
        }
        List<String> codes = SystemNoticeEvent.codesOfAudience(audience);
        wrapper.and(w -> w.in(Notice::getEventCode, codes)
                .or().isNull(Notice::getEventCode)
                .or().eq(Notice::getEventCode, ""));
    }

    private void applyAudienceFilter(LambdaUpdateWrapper<Notice> wrapper, String audienceParam) {
        SystemNoticeAudience audience = SystemNoticeAudience.fromParam(audienceParam);
        if (audience == null || audience == SystemNoticeAudience.BOTH) {
            return;
        }
        List<String> codes = SystemNoticeEvent.codesOfAudience(audience);
        wrapper.and(w -> w.in(Notice::getEventCode, codes)
                .or().isNull(Notice::getEventCode)
                .or().eq(Notice::getEventCode, ""));
    }

    private NoticeVo toVo(Notice notice) {
        NoticeVo vo = new NoticeVo();
        vo.setId(notice.getId());
        vo.setTitle(notice.getTitle());
        vo.setContent(notice.getContent());
        vo.setEventCode(notice.getEventCode());
        vo.setDataId(notice.getDataId());
        vo.setUrl(notice.getUrl());
        vo.setIsRead(notice.getIsRead());
        vo.setCreateTime(notice.getCreateTime());
        return vo;
    }
}
