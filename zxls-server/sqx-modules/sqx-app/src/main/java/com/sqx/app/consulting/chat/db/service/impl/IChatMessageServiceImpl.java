package com.sqx.app.consulting.chat.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consulting.chat.db.mapper.ChatMessageMapper;
import com.sqx.app.consulting.chat.db.service.IChatMessageService;
import com.sqx.app.consulting.chat.domain.entity.ChatMessage;
import org.springframework.stereotype.Service;

/**
 * 会话消息 服务实现类
 */
@Service
public class IChatMessageServiceImpl extends ServiceImpl<ChatMessageMapper, ChatMessage> implements IChatMessageService {
}
