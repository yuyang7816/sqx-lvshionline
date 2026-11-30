package com.sqx.app.consulting.notice.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.notice.domain.bo.NoticePageBo;
import com.sqx.app.consulting.notice.domain.bo.NoticeReadBo;
import com.sqx.app.consulting.notice.domain.enums.SystemNoticeEvent;
import com.sqx.app.consulting.notice.domain.vo.NoticeVo;

import java.util.Map;

/**
 * 系统通知业务服务
 */
public interface NoticeBizService {

    IPage<NoticeVo> page(NoticePageBo bo, Long userId);

    void read(NoticeReadBo bo, Long userId);

    long unreadCount(Long userId);

    /**
     * 按受众统计未读：user / practitioner；空则两端合计
     */
    long unreadCount(Long userId, String audience);

    /**
     * 发送系统通知（失败不影响主业务，内部吞异常并打日志）
     */
    void send(Long userId, SystemNoticeEvent event, Map<String, String> vars, Long dataId);

    /**
     * 发送系统通知（可覆盖跳转）
     */
    void send(Long userId, SystemNoticeEvent event, Map<String, String> vars, Long dataId, String url);

    /**
     * 按接收人 + dataId + 事件组覆盖同一条通知（不存在则新建）
     */
    void upsert(Long userId, SystemNoticeEvent event, Map<String, String> vars, Long dataId,
                SystemNoticeEvent... mergeEvents);

    /**
     * 全员广播（userId=0）
     */
    void broadcast(SystemNoticeEvent event, String title, String content, Long dataId, String url);
}
