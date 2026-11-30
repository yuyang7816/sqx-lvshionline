package com.sqx.app.consulting.notice.support;

import com.sqx.app.base.enums.ClientEnum;
import com.sqx.app.base.notification.core.enums.NotificationChannel;
import com.sqx.app.base.notification.core.model.NotificationRequest;
import com.sqx.app.base.notification.core.service.INotificationService;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.constants.SysConfigConstant;
import com.sqx.app.base.utils.SysConfigUtil;
import com.sqx.app.base.utils.wx.WxMaSubscribeMessage;
import com.sqx.app.consulting.notice.domain.enums.SystemNoticeEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * notice 落库后，按策略补发站内信 / 小程序订阅消息 / App 个推
 */
@Slf4j
@Component
public class SystemNoticeMultiChannelDispatcher {

    @Resource
    private INotificationService notificationService;
    @Resource
    private IUserService iUserService;

    public void dispatch(Long userId, SystemNoticeEvent event, String title, String content,
                         Long dataId, String url) {
        if (userId == null || userId <= 0L || event == null) {
            return;
        }
        String[] channels = SystemNoticeChannelPolicy.extraChannelCodes(event);
        if (channels.length == 0) {
            return;
        }
        try {
            UserEntity user = iUserService.getById(userId);
            NotificationRequest request = buildRequest(userId, user, event, title, content, dataId, url, channels);
            if (request == null) {
                return;
            }
            notificationService.send(request, channels);
        } catch (Exception e) {
            log.warn("多通道通知分发失败 userId={} event={}", userId, event.getCode(), e);
        }
    }

    private NotificationRequest buildRequest(Long userId, UserEntity user, SystemNoticeEvent event,
                                             String title, String content, Long dataId, String url,
                                             String[] channels) {
        Set<NotificationChannel> channelSet = SystemNoticeChannelPolicy.extraChannels(event);
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setTitle(StringUtils.defaultIfBlank(title, event.getTitle()));
        request.setContent(StringUtils.defaultString(content));
        request.setDataId(dataId);
        request.setUrl(StringUtils.defaultIfBlank(url, event.getDefaultUrl()));
        request.setType(SystemNoticeNotifyConstant.MESSAGES_TYPE_SYSTEM_NOTICE);
        request.setMsgNo(buildMsgNo(event, dataId));
        request.setClientType(ClientEnum.USER.getCode());

        if (user != null) {
            request.setCid(StringUtils.trimToNull(user.getClientId()));
        }

        if (channelSet.contains(NotificationChannel.MA)) {
            WxMaSubscribeMessage maMsg = buildMaMessage(user, event, request.getTitle(),
                    request.getContent(), request.getUrl());
            if (maMsg == null && channelSet.size() == 1) {
                // 仅 MA 且无法发送时直接返回，避免空跑
                log.info("跳过小程序订阅消息：模板或 openId 未配置 event={}", event.getCode());
            }
            request.setWxMaSubscribeMessage(maMsg);
        }

        if (channelSet.contains(NotificationChannel.APP) && StringUtils.isBlank(request.getCid())) {
            log.info("跳过个推：cid 为空 userId={} event={}", userId, event.getCode());
        }

        return request;
    }

    private WxMaSubscribeMessage buildMaMessage(UserEntity user, SystemNoticeEvent event,
                                                String title, String content, String url) {
        String templateId = StringUtils.trimToNull(
                SysConfigUtil.getConfigValue(SysConfigConstant.Notify.WX_MA_SUBSCRIBE_TEMPLATE_ID));
        if (StringUtils.isBlank(templateId)) {
            return null;
        }
        if (user == null || StringUtils.isBlank(user.getOpenId())) {
            return null;
        }
        WxMaSubscribeMessage message = new WxMaSubscribeMessage();
        message.setToUser(user.getOpenId());
        message.setTemplateId(templateId);
        message.setPage(toMaPage(url));
        List<WxMaSubscribeMessage.MsgData> data = new ArrayList<>(2);
        data.add(new WxMaSubscribeMessage.MsgData("thing1", truncateThing(title)));
        data.add(new WxMaSubscribeMessage.MsgData("thing2", truncateThing(content)));
        message.setData(data);
        return message;
    }

    private static String toMaPage(String url) {
        if (StringUtils.isBlank(url)) {
            return "pages/msg/noticeList";
        }
        String page = url.trim();
        if (page.startsWith("/")) {
            page = page.substring(1);
        }
        return page;
    }

    private static String truncateThing(String text) {
        if (StringUtils.isBlank(text)) {
            return "-";
        }
        String normalized = text.replace('\n', ' ').trim();
        if (normalized.length() <= SystemNoticeNotifyConstant.WX_THING_MAX_LEN) {
            return normalized;
        }
        return normalized.substring(0, SystemNoticeNotifyConstant.WX_THING_MAX_LEN - 1) + "…";
    }

    private static String buildMsgNo(SystemNoticeEvent event, Long dataId) {
        return event.getCode() + "_" + (dataId == null ? "0" : dataId) + "_"
                + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }
}
