package com.sqx.app.consulting.chat.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.chat.domain.bo.ChatAdminMessagePageBo;
import com.sqx.app.consulting.chat.domain.bo.ChatAdminSessionInfoBo;
import com.sqx.app.consulting.chat.domain.bo.ChatAdminSessionPageBo;
import com.sqx.app.consulting.chat.domain.vo.ChatAdminMessageVo;
import com.sqx.app.consulting.chat.domain.vo.ChatAdminSessionInfoVo;
import com.sqx.app.consulting.chat.domain.vo.ChatAdminSessionVo;

/**
 * 管理端会话监管服务
 */
public interface ChatAdminService {

    IPage<ChatAdminSessionVo> sessionPage(ChatAdminSessionPageBo bo);

    ChatAdminSessionInfoVo sessionInfo(ChatAdminSessionInfoBo bo);

    IPage<ChatAdminMessageVo> messagePage(ChatAdminMessagePageBo bo);
}
