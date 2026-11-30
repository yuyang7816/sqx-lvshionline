package com.sqx.app.base.message.service;

import com.sqx.app.base.message.domain.bo.InsertMessageBo;

/**
 * 用户消息/注销服务
 */
public interface AppMessageService {

    void insertMessage(Long tokenUserId, InsertMessageBo bo);
}
