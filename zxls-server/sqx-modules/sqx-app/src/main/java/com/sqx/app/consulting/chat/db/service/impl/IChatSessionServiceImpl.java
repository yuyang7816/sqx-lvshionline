package com.sqx.app.consulting.chat.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consulting.chat.db.mapper.ChatSessionMapper;
import com.sqx.app.consulting.chat.db.service.IChatSessionService;
import com.sqx.app.consulting.chat.domain.entity.ChatSession;
import org.springframework.stereotype.Service;

/**
 * 咨询会话 服务实现类
 */
@Service
public class IChatSessionServiceImpl extends ServiceImpl<ChatSessionMapper, ChatSession> implements IChatSessionService {
}
