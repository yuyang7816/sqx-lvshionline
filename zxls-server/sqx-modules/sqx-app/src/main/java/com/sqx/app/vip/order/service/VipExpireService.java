package com.sqx.app.vip.order.service;

/**
 * 会员到期扫描：临期提醒 + 到期失效
 */
public interface VipExpireService {

    /** 扫描临期（天数读 sys_config，默认 3）并发送提醒 */
    void remindExpireSoon();

    /** 扫描已到期但仍标记为会员的用户，清理状态并通知 */
    int processExpired();
}
