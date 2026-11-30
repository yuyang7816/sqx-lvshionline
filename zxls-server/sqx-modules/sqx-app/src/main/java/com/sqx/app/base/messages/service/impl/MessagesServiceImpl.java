package com.sqx.app.base.messages.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.messages.domain.vo.MessagesVo;
import com.sqx.app.base.messages.db.service.IMessagesService;
import com.sqx.app.base.messages.domain.bo.MessagesInfoBo;
import com.sqx.app.base.messages.domain.bo.MessagesPageBo;
import com.sqx.app.base.messages.domain.bo.MessagesSaveBo;
import com.sqx.app.base.messages.domain.bo.MessagesUpdateBo;
import com.sqx.app.base.messages.domain.entity.Messages;
import com.sqx.app.base.messages.service.MessagesService;
import com.sqx.app.consulting.notice.support.SystemNoticePublisher;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 消息信息表 服务实现类
 *
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-08-15 16:28:04
 */
@Service
public class MessagesServiceImpl implements MessagesService {

    @Resource
    private IMessagesService iMessagesService;
    @Resource
    private SystemNoticePublisher systemNoticePublisher;

    @Override
    public void saveInfo(MessagesSaveBo messagesSaveBo) {
        Messages messages = new Messages();
        BeanUtils.copyProperties(messagesSaveBo, messages);
        // type: Byte → Integer 需手动赋值
        if (messagesSaveBo.getType() != null) {
            messages.setType(messagesSaveBo.getType().intValue());
        }
        if (messagesSaveBo.getIsRead() != null) {
            messages.setIsRead(messagesSaveBo.getIsRead());
        } else if (messages.getIsRead() == null) {
            messages.setIsRead(0);
        }
        iMessagesService.save(messages);
        // 管理端系统公告同步写入 notice 广播，统一进入系统通知列表
        if (messages.getType() != null && messages.getType() == 1) {
            systemNoticePublisher.broadcast(messages.getTitle(), messages.getContent(),
                    messages.getId(), messages.getUrl());
        }
    }

    @Override
    public IPage<MessagesVo> pageInfo(MessagesPageBo messagesPageBo) {
        Page<Messages> initPage = PageUtil.initPage(messagesPageBo.getPage(), messagesPageBo.getLimit());

        IPage<MessagesVo> voIPage = iMessagesService.pageInfo(initPage, messagesPageBo);
        return voIPage;
    }

    @Override
    public MessagesVo info(MessagesInfoBo messagesInfoBo) {
        Messages messages = iMessagesService.getById(messagesInfoBo.getId());
        if (Objects.isNull(messages)) {
            throw new BizException("信息不存在");
        }

        MessagesVo vo = new MessagesVo();
        BeanUtils.copyProperties(messages, vo);
        return vo;
    }

    @Override
    public void updateInfo(MessagesUpdateBo messagesUpdateBo) {
        if (Objects.isNull(messagesUpdateBo) || Objects.isNull(messagesUpdateBo.getId())) {
            throw new BizException("信息不存在");
        }
        Messages messages = new Messages();
        messages.setId(messagesUpdateBo.getId());
        // 仅更新非空字段；isRead 必须与实体 Integer 一致，否则 BeanUtils 拷贝失败导致已读不落库
        if (messagesUpdateBo.getTitle() != null) {
            messages.setTitle(messagesUpdateBo.getTitle());
        }
        if (messagesUpdateBo.getContent() != null) {
            messages.setContent(messagesUpdateBo.getContent());
        }
        if (messagesUpdateBo.getImageUrls() != null) {
            messages.setImageUrls(messagesUpdateBo.getImageUrls());
        }
        if (messagesUpdateBo.getUrl() != null) {
            messages.setUrl(messagesUpdateBo.getUrl());
        }
        if (messagesUpdateBo.getType() != null) {
            messages.setType(messagesUpdateBo.getType().intValue());
        }
        if (messagesUpdateBo.getUserId() != null) {
            messages.setUserId(messagesUpdateBo.getUserId());
        }
        if (messagesUpdateBo.getDataId() != null) {
            messages.setDataId(messagesUpdateBo.getDataId());
        }
        if (messagesUpdateBo.getIsRead() != null) {
            messages.setIsRead(messagesUpdateBo.getIsRead());
        }
        iMessagesService.updateById(messages);
    }

    @Override
    public void readAllSystem(Long userId) {
        if (userId == null) {
            return;
        }
        iMessagesService.update(new LambdaUpdateWrapper<Messages>()
                .eq(Messages::getUserId, userId)
                .eq(Messages::getType, 1)
                .eq(Messages::getIsRead, 0)
                .set(Messages::getIsRead, 1));
    }

    @Override
    public void delete(MessagesInfoBo messagesInfoBo) {
        iMessagesService.removeById(messagesInfoBo.getId());
    }
}
