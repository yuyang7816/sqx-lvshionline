package com.sqx.app.consulting.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.consulting.chat.db.service.IChatMessageService;
import com.sqx.app.consulting.chat.db.service.IChatSessionService;
import com.sqx.app.consulting.chat.domain.bo.ChatSendBo;
import com.sqx.app.consulting.chat.domain.bo.ChatSessionInfoBo;
import com.sqx.app.consulting.chat.domain.bo.ChatSessionPageBo;
import com.sqx.app.consulting.chat.domain.entity.ChatMessage;
import com.sqx.app.consulting.chat.domain.entity.ChatSession;
import com.sqx.app.consulting.chat.domain.vo.ChatContentListVo;
import com.sqx.app.consulting.chat.domain.vo.ChatMessageVo;
import com.sqx.app.consulting.chat.domain.vo.ChatSessionInfoVo;
import com.sqx.app.consulting.chat.domain.vo.ChatSessionVo;
import com.sqx.app.consulting.chat.domain.vo.ChatUnreadCountVo;
import com.sqx.app.consulting.chat.service.ChatBizService;
import com.sqx.app.consulting.chat.support.ChatPushService;
import com.sqx.app.consulting.chat.support.ChatSupport;
import com.sqx.app.consulting.common.enums.ConsultingBizError;
import com.sqx.app.consulting.common.enums.OrderStatus;
import com.sqx.app.consulting.consultingProfile.db.service.IConsultingProfileService;
import com.sqx.app.consulting.consultingProfile.domain.entity.ConsultingProfile;
import com.sqx.app.consulting.evaluate.db.service.IEvaluateService;
import com.sqx.app.consulting.evaluate.domain.entity.Evaluate;
import com.sqx.app.consulting.follow.db.service.IUserFollowService;
import com.sqx.app.consulting.follow.domain.entity.UserFollow;
import com.sqx.app.consulting.indent.db.service.IIndentService;
import com.sqx.app.consulting.indent.domain.entity.Indent;
import com.sqx.app.consulting.indent.domain.vo.IndentEvaluateBriefVo;
import com.sqx.app.consulting.indent.support.IndentOrderSupport;
import com.sqx.app.consulting.notice.service.NoticeBizService;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerTroubleService;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import com.sqx.app.consulting.practitioner.domain.entity.PractitionerTrouble;
import com.sqx.app.consulting.trouble.db.service.ITroubleService;
import com.sqx.app.consulting.trouble.domain.entity.Trouble;
import com.sqx.common.core.enums.SystemErrorCode;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 会话 IM 业务实现（§4.11）
 */
@Slf4j
@Service
public class ChatBizServiceImpl implements ChatBizService {

    private static final List<Integer> VISIBLE_ORDER_STATUSES = Arrays.asList(
            OrderStatus.PENDING_CONSULT.getCode(),
            OrderStatus.CONSULTING.getCode(),
            OrderStatus.PENDING_EVALUATE.getCode(),
            OrderStatus.COMPLETED.getCode(),
            OrderStatus.REFUNDING.getCode(),
            OrderStatus.REFUNDED.getCode()
    );

    @Resource
    private IChatSessionService iChatSessionService;
    @Resource
    private IChatMessageService iChatMessageService;
    @Resource
    private IIndentService iIndentService;
    @Resource
    private IPractitionerService iPractitionerService;
    @Resource
    private IPractitionerTroubleService iPractitionerTroubleService;
    @Resource
    private ITroubleService iTroubleService;
    @Resource
    private IConsultingProfileService iConsultingProfileService;
    @Resource
    private IUserService iUserService;
    @Resource
    private IUserFollowService iUserFollowService;
    @Resource
    private IEvaluateService iEvaluateService;
    @Resource
    private ChatPushService chatPushService;
    @Resource
    private NoticeBizService noticeBizService;
    @Resource
    private ObjectMapper objectMapper;

    @Override
    public IPage<ChatSessionVo> sessionPage(ChatSessionPageBo bo, Long userId) {
        List<ChatSession> sessions = loadVisibleSessions(userId);
        if (sessions.isEmpty()) {
            return emptyPage(bo);
        }

        Map<Long, Indent> indentMap = loadIndentMap(sessions);
        Map<Long, Practitioner> practitionerMap = loadPractitionerMap(new ArrayList<>(indentMap.values()));
        Map<Long, ConsultingProfile> profileMap = loadProfileMap(new ArrayList<>(indentMap.values()));
        Map<Long, UserEntity> userMap = loadUserMap(new ArrayList<>(indentMap.values()));
        Map<Long, String> troubleMap = loadTroubleNameMap(practitionerMap.values().stream()
                .map(Practitioner::getId).collect(Collectors.toList()));
        String viewerRole = StringUtils.trimToEmpty(bo.getViewerRole()).toLowerCase();

        Map<String, ChatSessionVo> merged = new LinkedHashMap<>();
        for (ChatSession session : sessions) {
            Indent indent = indentMap.get(session.getOrderId());
            if (indent == null || !VISIBLE_ORDER_STATUSES.contains(indent.getOrderStatus())) {
                continue;
            }
            boolean asUser = Objects.equals(indent.getUserId(), userId);
            if ("user".equals(viewerRole) && !asUser) {
                continue;
            }
            if ("practitioner".equals(viewerRole) && asUser) {
                continue;
            }
            ChatSessionVo vo = toSessionVo(session, indent, userId, practitionerMap, profileMap, userMap, troubleMap);
            if (!matchKeyword(vo, indent, bo.getKeyword())) {
                continue;
            }
            String peerKey = peerMergeKey(session, indent, userId);
            ChatSessionVo exist = merged.get(peerKey);
            if (exist == null) {
                merged.put(peerKey, vo);
            } else {
                mergePeerSession(exist, vo);
            }
        }
        List<ChatSessionVo> all = new ArrayList<>(merged.values());
        if (Boolean.TRUE.equals(bo.getUnread())) {
            all.removeIf(item -> item.getUnreadCount() == null || item.getUnreadCount() <= 0);
        }

        all.sort((a, b) -> {
            if (a.getLastTime() == null && b.getLastTime() == null) {
                return 0;
            }
            if (a.getLastTime() == null) {
                return 1;
            }
            if (b.getLastTime() == null) {
                return -1;
            }
            return b.getLastTime().compareTo(a.getLastTime());
        });

        Page<ChatSessionVo> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        return PageUtil.manualPage(page, all);
    }

    @Override
    public ChatSessionInfoVo sessionInfo(ChatSessionInfoBo bo, Long userId) {
        SessionContext ctx = resolveSessionContext(
                ChatSupport.resolveConversationId(null, null, bo.getOrderId(), bo.getSessionId()), userId);
        return buildSessionInfo(ctx, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatContentListVo selectChatContent(Long chatConversationId, Long indentId,
                                                Long page, Long limit, Long userId) {
        return selectChatContent(chatConversationId, indentId, page, limit, userId, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatContentListVo selectChatContent(Long chatConversationId, Long indentId,
                                                Long page, Long limit, Long userId, Boolean peerAll) {
        SessionContext ctx = resolveSessionContext(
                ChatSupport.resolveConversationId(chatConversationId, indentId, null, null), userId);
        List<Long> sessionIds = Boolean.FALSE.equals(peerAll)
                ? Collections.singletonList(ctx.session.getId())
                : loadPeerSessionIds(ctx);
        Page<ChatMessage> mpPage = PageUtil.initPage(page, limit);
        IPage<ChatMessage> entityPage = iChatMessageService.page(mpPage, new LambdaQueryWrapper<ChatMessage>()
                .in(ChatMessage::getSessionId, sessionIds)
                .orderByDesc(ChatMessage::getCreateTime));

        Map<Long, UserEntity> avatarMap = loadSenderAvatarMap(entityPage.getRecords());
        List<ChatMessageVo> list = entityPage.getRecords().stream()
                .map(msg -> toMessageVo(msg, avatarMap.get(msg.getSenderUserId())))
                .collect(Collectors.toList());

        clearUnread(ctx, userId);

        ChatContentListVo vo = new ChatContentListVo();
        vo.setList(list);
        vo.setTotal(entityPage.getTotal());
        return vo;
    }

    @Override
    public List<ChatSessionVo> peerSessionList(Long conversationId, Long userId) {
        SessionContext ctx = resolveSessionContext(conversationId, userId);
        List<ChatSession> peers = loadPeerSessions(ctx);
        Map<Long, Indent> indentMap = loadIndentMap(peers);
        Map<Long, Practitioner> practitionerMap = loadPractitionerMap(new ArrayList<>(indentMap.values()));
        Map<Long, ConsultingProfile> profileMap = loadProfileMap(new ArrayList<>(indentMap.values()));
        Map<Long, UserEntity> userMap = loadUserMap(new ArrayList<>(indentMap.values()));
        Map<Long, String> troubleMap = loadTroubleNameMap(practitionerMap.values().stream()
                .map(Practitioner::getId).collect(Collectors.toList()));
        List<ChatSessionVo> list = new ArrayList<>();
        for (ChatSession session : peers) {
            Indent indent = indentMap.get(session.getOrderId());
            if (indent == null) {
                continue;
            }
            list.add(toSessionVo(session, indent, userId, practitionerMap, profileMap, userMap, troubleMap));
        }
        list.sort((a, b) -> {
            if (a.getLastTime() == null && b.getLastTime() == null) {
                return 0;
            }
            if (a.getLastTime() == null) {
                return 1;
            }
            if (b.getLastTime() == null) {
                return -1;
            }
            return b.getLastTime().compareTo(a.getLastTime());
        });
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatMessageVo send(ChatSendBo bo, Long userId) {
        Long conversationId = ChatSupport.resolveConversationId(
                bo.getChatConversationId(), bo.getIndentId(), null, bo.getSessionId());
        SessionContext ctx = resolveSessionContext(conversationId, userId);
        return doSend(ctx, userId, bo.getMessageType(), bo.getContent());
    }

    @Override
    public Integer getChatStatus(Long chatConversationId, Long userId) {
        SessionContext ctx = resolveSessionContext(chatConversationId, userId);
        return ChatSupport.chatStatusValue(ctx.indent.getOrderStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long chatConversationId, Long userId) {
        SessionContext ctx = resolveSessionContext(chatConversationId, userId);
        ChatSession update = new ChatSession();
        update.setId(ctx.session.getId());
        if (ctx.viewerRole == ViewerRole.USER) {
            update.setUserHidden(1);
        } else {
            update.setPractitionerHidden(1);
        }
        iChatSessionService.updateById(update);
    }

    @Override
    public ChatUnreadCountVo unreadCount(Long userId) {
        ChatUnreadCountVo vo = new ChatUnreadCountVo();
        vo.setUserUnread(0);
        vo.setPractitionerUnread(0);
        vo.setChatUnread(0);
        int userNotice = (int) Math.min(Integer.MAX_VALUE, noticeBizService.unreadCount(userId, "user"));
        int practitionerNotice = (int) Math.min(Integer.MAX_VALUE, noticeBizService.unreadCount(userId, "practitioner"));
        vo.setUserNoticeUnread(userNotice);
        vo.setPractitionerNoticeUnread(practitionerNotice);
        // 合计按真实未读条数，避免 BOTH 事件在分端统计中被加两次
        vo.setNoticeUnread((int) Math.min(Integer.MAX_VALUE, noticeBizService.unreadCount(userId, null)));
        List<ChatSession> sessions = loadVisibleSessions(userId);
        if (sessions.isEmpty()) {
            return vo;
        }
        Map<Long, Indent> indentMap = loadIndentMap(sessions);
        Practitioner practitioner = iPractitionerService.getOne(new QueryWrapper<Practitioner>().lambda()
                .eq(Practitioner::getUserId, userId).last("LIMIT 1"));
        int userSum = 0;
        int practitionerSum = 0;
        int chatSum = 0;
        for (ChatSession session : sessions) {
            Indent indent = indentMap.get(session.getOrderId());
            if (indent == null || !VISIBLE_ORDER_STATUSES.contains(indent.getOrderStatus())) {
                continue;
            }
            if (Objects.equals(indent.getUserId(), userId)) {
                int n = safeCount(session.getUserUnread());
                userSum += n;
                chatSum += n;
            } else if (practitioner != null && Objects.equals(indent.getPractitionerId(), practitioner.getId())) {
                int n = safeCount(session.getPractitionerUnread());
                practitionerSum += n;
                chatSum += n;
            }
        }
        vo.setUserUnread(userSum);
        vo.setPractitionerUnread(practitionerSum);
        vo.setChatUnread(chatSum);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleWsMessage(String payload, Long senderUserId) {
        if (StringUtils.isBlank(payload)) {
            return;
        }
        try {
            ChatSendBo bo = objectMapper.readValue(payload, ChatSendBo.class);
            Long sender = senderUserId != null ? senderUserId : bo.getUserId();
            if (sender == null) {
                throw new BizException(AppError.VALIDATE_FAILED);
            }
            send(bo, sender);
        } catch (BizException ex) {
            throw ex;
        } catch (Exception ex) {
            log.warn("WebSocket 消息解析失败 payload={}", payload, ex);
            throw new BizException(AppError.VALIDATE_FAILED);
        }
    }

    private ChatMessageVo doSend(SessionContext ctx, Long senderUserId, Integer messageType, String content) {
        if (messageType == null || StringUtils.isBlank(content)) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        if (!ChatSupport.isChatActive(ctx.indent.getOrderStatus())) {
            throw new BizException(ConsultingBizError.SESSION_ENDED);
        }
        if (!Objects.equals(ctx.indent.getUserId(), senderUserId)
                && !Objects.equals(ctx.practitioner.getUserId(), senderUserId)) {
            throw new BizException(SystemErrorCode.FORBIDDEN);
        }

        ChatMessage message = new ChatMessage();
        message.setSessionId(ctx.session.getId());
        message.setSenderUserId(senderUserId);
        message.setMessageType(messageType);
        message.setContent(content.trim());
        iChatMessageService.save(message);

        ChatSession sessionUpdate = new ChatSession();
        sessionUpdate.setId(ctx.session.getId());
        sessionUpdate.setLastMsg(ChatSupport.lastMsgText(messageType, content));
        sessionUpdate.setLastTime(message.getCreateTime() != null ? message.getCreateTime() : java.time.LocalDateTime.now());
        if (Objects.equals(senderUserId, ctx.indent.getUserId())) {
            sessionUpdate.setPractitionerUnread(safeCount(ctx.session.getPractitionerUnread()) + 1);
            sessionUpdate.setUserUnread(0);
        } else {
            sessionUpdate.setUserUnread(safeCount(ctx.session.getUserUnread()) + 1);
            sessionUpdate.setPractitionerUnread(0);
        }
        iChatSessionService.updateById(sessionUpdate);

        UserEntity sender = iUserService.getById(senderUserId);
        ChatMessageVo vo = toMessageVo(message, sender);

        Long peerUserId = Objects.equals(senderUserId, ctx.indent.getUserId())
                ? ctx.practitioner.getUserId() : ctx.indent.getUserId();
        chatPushService.pushNewMessage(peerUserId, vo);
        return vo;
    }

    private void clearUnread(SessionContext ctx, Long userId) {
        List<ChatSession> peers = loadPeerSessions(ctx);
        for (ChatSession session : peers) {
            ChatSession update = new ChatSession();
            update.setId(session.getId());
            if (ctx.viewerRole == ViewerRole.USER) {
                if (safeCount(session.getUserUnread()) > 0) {
                    update.setUserUnread(0);
                    iChatSessionService.updateById(update);
                }
            } else if (safeCount(session.getPractitionerUnread()) > 0) {
                update.setPractitionerUnread(0);
                iChatSessionService.updateById(update);
            }
        }
    }

    /** 同一用户+律师的可见会话（含历史订单），用于合并聊天记录 */
    private List<ChatSession> loadPeerSessions(SessionContext ctx) {
        Long userId = ctx.session.getUserId() != null ? ctx.session.getUserId() : ctx.indent.getUserId();
        Long practitionerId = ctx.session.getPractitionerId() != null
                ? ctx.session.getPractitionerId() : ctx.indent.getPractitionerId();
        if (userId == null || practitionerId == null) {
            return Collections.singletonList(ctx.session);
        }
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<ChatSession>()
                .eq(ChatSession::getUserId, userId)
                .eq(ChatSession::getPractitionerId, practitionerId);
        if (ctx.viewerRole == ViewerRole.USER) {
            wrapper.eq(ChatSession::getUserHidden, 0);
        } else {
            wrapper.eq(ChatSession::getPractitionerHidden, 0);
        }
        List<ChatSession> list = iChatSessionService.list(wrapper);
        if (list == null || list.isEmpty()) {
            return Collections.singletonList(ctx.session);
        }
        return list;
    }

    private List<Long> loadPeerSessionIds(SessionContext ctx) {
        List<Long> ids = loadPeerSessions(ctx).stream()
                .map(ChatSession::getId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (ids.isEmpty() && ctx.session.getId() != null) {
            ids.add(ctx.session.getId());
        }
        return ids;
    }

    private SessionContext resolveSessionContext(Long conversationId, Long userId) {
        if (conversationId == null) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        ChatSession session = iChatSessionService.getOne(new LambdaQueryWrapper<ChatSession>()
                .eq(ChatSession::getOrderId, conversationId)
                .last("LIMIT 1"));
        if (session == null) {
            session = iChatSessionService.getById(conversationId);
        }
        if (session == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        Indent indent = iIndentService.getById(session.getOrderId());
        if (indent == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        Practitioner practitioner = iPractitionerService.getById(session.getPractitionerId());
        if (practitioner == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        ViewerRole role = resolveViewerRole(userId);
        if (Objects.equals(indent.getUserId(), userId)) {
            if (ChatSupport.isHiddenForUser(session.getUserHidden())) {
                throw new BizException(AppError.INFO_NOT_FOUND);
            }
            role = ViewerRole.USER;
        } else if (Objects.equals(practitioner.getUserId(), userId)) {
            if (ChatSupport.isHiddenForPractitioner(session.getPractitionerHidden())) {
                throw new BizException(AppError.INFO_NOT_FOUND);
            }
            role = ViewerRole.PRACTITIONER;
        } else {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return new SessionContext(session, indent, practitioner, role);
    }

    private ChatSessionInfoVo buildSessionInfo(SessionContext ctx, Long userId) {
        ConsultingProfile profile = ctx.indent.getProfileId() == null ? null
                : iConsultingProfileService.getById(ctx.indent.getProfileId());
        Evaluate evaluate = iEvaluateService.getOne(new LambdaQueryWrapper<Evaluate>()
                .eq(Evaluate::getOrderId, ctx.indent.getId()).last("LIMIT 1"));
        String troubleName = loadPrimaryTroubleName(ctx.practitioner.getId());

        ChatSessionInfoVo vo = new ChatSessionInfoVo();
        vo.setViewRole(ctx.viewerRole.code);
        vo.setOrderId(ctx.indent.getId());
        vo.setSessionId(ctx.session.getId());
        vo.setOrderStatus(ctx.indent.getOrderStatus());
        vo.setConsultType(ctx.indent.getConsultType());
        vo.setConsultTypeText(IndentOrderSupport.consultTypeText(ctx.indent.getConsultType()));
        vo.setTroubleName(troubleName);
        vo.setDescription(ctx.indent.getDescription());
        vo.setImages(parseImagesJson(ctx.indent.getImagesJson()));
        vo.setEffectiveTime(IndentOrderSupport.DEFAULT_EFFECTIVE_HOURS);
        vo.setAppointTime(ctx.indent.getAppointTime());
        vo.setPractitionerName(ctx.practitioner.getName());
        vo.setPractitionerAvatar(ctx.practitioner.getAvatar());
        vo.setPractitionerTitle(ctx.practitioner.getTitles());
        vo.setScore(ctx.practitioner.getScore());
        vo.setServiceCount(ctx.practitioner.getServiceCount());
        vo.setOnline(ctx.practitioner.getOnlineStatus());
        vo.setFollow(isFollowed(userId, ctx.practitioner.getId()));
        if (profile != null) {
            vo.setVisitorName(profile.getName());
            vo.setVisitorAge(profile.getAge());
            vo.setVisitorSex(profile.getSex());
        }
        vo.setEvaluateStatus(evaluate == null ? 0 : 1);
        if (evaluate != null) {
            vo.setEvaluateInfo(toEvaluateBrief(evaluate));
        }
        return vo;
    }

    private List<ChatSession> loadVisibleSessions(Long userId) {
        Practitioner practitioner = iPractitionerService.getOne(new QueryWrapper<Practitioner>().lambda()
                .eq(Practitioner::getUserId, userId).last("LIMIT 1"));
        Set<Long> sessionIds = new HashSet<>();
        List<ChatSession> result = new ArrayList<>();

        List<ChatSession> userSessions = iChatSessionService.list(new LambdaQueryWrapper<ChatSession>()
                .eq(ChatSession::getUserId, userId)
                .eq(ChatSession::getUserHidden, 0));
        for (ChatSession session : userSessions) {
            if (sessionIds.add(session.getId())) {
                result.add(session);
            }
        }
        if (practitioner != null) {
            List<ChatSession> practitionerSessions = iChatSessionService.list(new LambdaQueryWrapper<ChatSession>()
                    .eq(ChatSession::getPractitionerId, practitioner.getId())
                    .eq(ChatSession::getPractitionerHidden, 0));
            for (ChatSession session : practitionerSessions) {
                if (sessionIds.add(session.getId())) {
                    result.add(session);
                }
            }
        }
        return result;
    }

    private ChatSessionVo toSessionVo(ChatSession session, Indent indent, Long viewerUserId,
                                      Map<Long, Practitioner> practitionerMap,
                                      Map<Long, ConsultingProfile> profileMap,
                                      Map<Long, UserEntity> userMap,
                                      Map<Long, String> troubleMap) {
        Practitioner practitioner = practitionerMap.get(indent.getPractitionerId());
        ConsultingProfile profile = profileMap.get(indent.getProfileId());
        boolean asUser = Objects.equals(indent.getUserId(), viewerUserId);

        ChatSessionVo vo = new ChatSessionVo();
        vo.setSessionId(session.getId());
        vo.setOrderId(indent.getId());
        vo.setConsultTypeText(IndentOrderSupport.consultTypeText(indent.getConsultType()));
        vo.setTroubleName(troubleMap.getOrDefault(indent.getPractitionerId(), ""));
        vo.setLastContent(session.getLastMsg());
        vo.setLastTime(session.getLastTime());
        vo.setOrderStatus(indent.getOrderStatus());

        if (asUser && practitioner != null) {
            vo.setPeerName(practitioner.getName());
            vo.setPeerAvatar(practitioner.getAvatar());
            vo.setUnreadCount(safeCount(session.getUserUnread()));
        } else if (profile != null) {
            vo.setPeerName(profile.getName());
            UserEntity user = userMap.get(indent.getUserId());
            vo.setPeerAvatar(user == null ? null : user.getAvatar());
            vo.setUnreadCount(safeCount(session.getPractitionerUnread()));
        } else {
            vo.setPeerName("");
            vo.setUnreadCount(0);
        }
        return vo;
    }

    /** 同一对方只保留一条：用户侧按律师，律师侧按委托人 */
    private String peerMergeKey(ChatSession session, Indent indent, Long viewerUserId) {
        if (Objects.equals(indent.getUserId(), viewerUserId)) {
            Long practitionerId = indent.getPractitionerId() != null
                    ? indent.getPractitionerId() : session.getPractitionerId();
            if (practitionerId != null) {
                return "p:" + practitionerId;
            }
        } else {
            Long peerUserId = indent.getUserId() != null ? indent.getUserId() : session.getUserId();
            if (peerUserId != null) {
                return "u:" + peerUserId;
            }
        }
        return "s:" + session.getId();
    }

    private void mergePeerSession(ChatSessionVo target, ChatSessionVo incoming) {
        int unread = safeCount(target.getUnreadCount()) + safeCount(incoming.getUnreadCount());
        boolean incomingNewer = incoming.getLastTime() != null
                && (target.getLastTime() == null || incoming.getLastTime().isAfter(target.getLastTime()));
        if (incomingNewer) {
            target.setSessionId(incoming.getSessionId());
            target.setOrderId(incoming.getOrderId());
            target.setLastContent(incoming.getLastContent());
            target.setLastTime(incoming.getLastTime());
            target.setConsultTypeText(incoming.getConsultTypeText());
            target.setTroubleName(incoming.getTroubleName());
            target.setOrderStatus(incoming.getOrderStatus());
            if (StringUtils.isNotBlank(incoming.getPeerName())) {
                target.setPeerName(incoming.getPeerName());
            }
            if (StringUtils.isNotBlank(incoming.getPeerAvatar())) {
                target.setPeerAvatar(incoming.getPeerAvatar());
            }
        }
        target.setUnreadCount(unread);
    }

    private boolean matchKeyword(ChatSessionVo vo, Indent indent, String keyword) {
        if (StringUtils.isBlank(keyword)) {
            return true;
        }
        String kw = keyword.trim().toLowerCase();
        return containsIgnoreCase(vo.getPeerName(), kw)
                || containsIgnoreCase(vo.getLastContent(), kw)
                || containsIgnoreCase(vo.getTroubleName(), kw)
                || containsIgnoreCase(indent.getOrderNo(), kw);
    }

    private boolean containsIgnoreCase(String source, String keyword) {
        return source != null && source.toLowerCase().contains(keyword);
    }

    private ChatMessageVo toMessageVo(ChatMessage message, UserEntity sender) {
        ChatMessageVo vo = new ChatMessageVo();
        vo.setUserId(message.getSenderUserId());
        vo.setSenderUserId(message.getSenderUserId());
        vo.setMessageType(message.getMessageType());
        vo.setContent(message.getContent());
        vo.setCreateTime(message.getCreateTime());
        if (sender != null) {
            vo.setAvatar(sender.getAvatar());
        }
        return vo;
    }

    private IndentEvaluateBriefVo toEvaluateBrief(Evaluate evaluate) {
        IndentEvaluateBriefVo brief = new IndentEvaluateBriefVo();
        brief.setStar(evaluate.getStar());
        brief.setSatisfactionFlag(evaluate.getStar());
        brief.setTags(evaluate.getTags());
        brief.setEvaluateTags(evaluate.getTags());
        brief.setContent(evaluate.getContent());
        brief.setEvaluateMessage(evaluate.getContent());
        return brief;
    }

    private ViewerRole resolveViewerRole(Long userId) {
        Practitioner practitioner = iPractitionerService.getOne(new QueryWrapper<Practitioner>().lambda()
                .eq(Practitioner::getUserId, userId).last("LIMIT 1"));
        return practitioner != null ? ViewerRole.PRACTITIONER : ViewerRole.USER;
    }

    private Map<Long, Indent> loadIndentMap(List<ChatSession> sessions) {
        List<Long> orderIds = sessions.stream().map(ChatSession::getOrderId).distinct().collect(Collectors.toList());
        if (orderIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return iIndentService.listByIds(orderIds).stream()
                .collect(Collectors.toMap(Indent::getId, i -> i, (a, b) -> a));
    }

    private Map<Long, Practitioner> loadPractitionerMap(List<Indent> indents) {
        List<Long> ids = indents.stream().map(Indent::getPractitionerId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return iPractitionerService.listByIds(ids).stream()
                .collect(Collectors.toMap(Practitioner::getId, p -> p, (a, b) -> a));
    }

    private Map<Long, ConsultingProfile> loadProfileMap(List<Indent> indents) {
        List<Long> ids = indents.stream().map(Indent::getProfileId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return iConsultingProfileService.listByIds(ids).stream()
                .collect(Collectors.toMap(ConsultingProfile::getId, p -> p, (a, b) -> a));
    }

    private Map<Long, UserEntity> loadUserMap(List<Indent> indents) {
        List<Long> ids = indents.stream().map(Indent::getUserId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return iUserService.listByIds(ids).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u, (a, b) -> a));
    }

    private Map<Long, UserEntity> loadSenderAvatarMap(List<ChatMessage> messages) {
        List<Long> ids = messages.stream().map(ChatMessage::getSenderUserId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return iUserService.listByIds(ids).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u, (a, b) -> a));
    }

    private Map<Long, String> loadTroubleNameMap(List<Long> practitionerIds) {
        if (practitionerIds == null || practitionerIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<PractitionerTrouble> relations = iPractitionerTroubleService.list(new LambdaQueryWrapper<PractitionerTrouble>()
                .in(PractitionerTrouble::getPractitionerId, practitionerIds)
                .orderByAsc(PractitionerTrouble::getId));
        Map<Long, Long> firstTroubleId = new HashMap<>();
        for (PractitionerTrouble relation : relations) {
            firstTroubleId.putIfAbsent(relation.getPractitionerId(), relation.getTroubleId());
        }
        if (firstTroubleId.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, String> troubleNames = iTroubleService.listByIds(firstTroubleId.values()).stream()
                .collect(Collectors.toMap(Trouble::getId, Trouble::getName, (a, b) -> a));
        Map<Long, String> result = new HashMap<>();
        firstTroubleId.forEach((practitionerId, troubleId) ->
                result.put(practitionerId, troubleNames.getOrDefault(troubleId, "")));
        return result;
    }

    private String loadPrimaryTroubleName(Long practitionerId) {
        Map<Long, String> map = loadTroubleNameMap(Collections.singletonList(practitionerId));
        return map.getOrDefault(practitionerId, "");
    }

    private List<String> parseImagesJson(String imagesJson) {
        if (StringUtils.isBlank(imagesJson)) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(imagesJson, new TypeReference<List<String>>() {
            });
        } catch (Exception ex) {
            return Collections.emptyList();
        }
    }

    private boolean isFollowed(Long userId, Long practitionerId) {
        if (userId == null || practitionerId == null) {
            return false;
        }
        return iUserFollowService.count(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getUserId, userId)
                .eq(UserFollow::getPractitionerId, practitionerId)) > 0;
    }

    private int safeCount(Integer value) {
        return value == null ? 0 : value;
    }

    private IPage<ChatSessionVo> emptyPage(ChatSessionPageBo bo) {
        Page<ChatSessionVo> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        return PageUtil.manualPage(page, Collections.emptyList());
    }

    private enum ViewerRole {
        USER("user"),
        PRACTITIONER("practitioner");

        private final String code;

        ViewerRole(String code) {
            this.code = code;
        }
    }

    private static final class SessionContext {
        private final ChatSession session;
        private final Indent indent;
        private final Practitioner practitioner;
        private final ViewerRole viewerRole;

        private SessionContext(ChatSession session, Indent indent, Practitioner practitioner, ViewerRole viewerRole) {
            this.session = session;
            this.indent = indent;
            this.practitioner = practitioner;
            this.viewerRole = viewerRole;
        }
    }
}
