package com.sqx.app.consulting.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.consulting.chat.db.service.IChatMessageService;
import com.sqx.app.consulting.chat.db.service.IChatSessionService;
import com.sqx.app.consulting.chat.domain.bo.ChatAdminMessagePageBo;
import com.sqx.app.consulting.chat.domain.bo.ChatAdminSessionInfoBo;
import com.sqx.app.consulting.chat.domain.bo.ChatAdminSessionPageBo;
import com.sqx.app.consulting.chat.domain.entity.ChatMessage;
import com.sqx.app.consulting.chat.domain.entity.ChatSession;
import com.sqx.app.consulting.chat.domain.vo.ChatAdminMessageVo;
import com.sqx.app.consulting.chat.domain.vo.ChatAdminSessionInfoVo;
import com.sqx.app.consulting.chat.domain.vo.ChatAdminSessionVo;
import com.sqx.app.consulting.chat.service.ChatAdminService;
import com.sqx.app.consulting.indent.db.service.IIndentService;
import com.sqx.app.consulting.indent.domain.entity.Indent;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 管理端会话监管服务实现
 * <p>
 * 与用户端/律师端一致：同一用户 + 同一律师合并为一条会话。
 */
@Service
public class ChatAdminServiceImpl implements ChatAdminService {

    @Resource
    private IChatSessionService iChatSessionService;
    @Resource
    private IChatMessageService iChatMessageService;
    @Resource
    private IUserService iUserService;
    @Resource
    private IPractitionerService iPractitionerService;
    @Resource
    private IIndentService iIndentService;

    @Override
    public IPage<ChatAdminSessionVo> sessionPage(ChatAdminSessionPageBo bo) {
        Page<ChatAdminSessionVo> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
        if (bo.getUserId() != null) {
            wrapper.eq(ChatSession::getUserId, bo.getUserId());
        }
        if (bo.getPractitionerId() != null) {
            wrapper.eq(ChatSession::getPractitionerId, bo.getPractitionerId());
        }

        Long orderId = bo.getOrderId();
        if (orderId == null && StringUtils.isNotBlank(bo.getOrderNo())) {
            Indent indent = iIndentService.getOne(new LambdaQueryWrapper<Indent>()
                    .eq(Indent::getOrderNo, bo.getOrderNo().trim())
                    .last("LIMIT 1"));
            if (indent == null) {
                return PageUtil.manualPage(page, Collections.emptyList());
            }
            orderId = indent.getId();
        }
        if (orderId != null) {
            ChatSession orderSession = iChatSessionService.getOne(new LambdaQueryWrapper<ChatSession>()
                    .eq(ChatSession::getOrderId, orderId)
                    .last("LIMIT 1"));
            if (orderSession == null) {
                return PageUtil.manualPage(page, Collections.emptyList());
            }
            if (bo.getUserId() != null && !Objects.equals(bo.getUserId(), orderSession.getUserId())) {
                return PageUtil.manualPage(page, Collections.emptyList());
            }
            if (bo.getPractitionerId() != null
                    && !Objects.equals(bo.getPractitionerId(), orderSession.getPractitionerId())) {
                return PageUtil.manualPage(page, Collections.emptyList());
            }
            // 按订单定位到「用户+律师」对，而不是只查该订单会话
            wrapper.eq(ChatSession::getUserId, orderSession.getUserId())
                    .eq(ChatSession::getPractitionerId, orderSession.getPractitionerId());
        }

        wrapper.orderByDesc(ChatSession::getLastTime);
        List<ChatSession> sessions = iChatSessionService.list(wrapper);
        List<ChatAdminSessionVo> merged = mergePeerSessions(assembleSessionVoList(sessions));

        if (StringUtils.isNotBlank(bo.getKeyword())) {
            String kw = bo.getKeyword().trim().toLowerCase();
            merged.removeIf(vo -> vo.getLastMsg() == null || !vo.getLastMsg().toLowerCase().contains(kw));
        }

        merged.sort(Comparator
                .comparing(ChatAdminSessionVo::getLastTime, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(ChatAdminSessionVo::getSessionId, Comparator.nullsLast(Comparator.reverseOrder())));

        return PageUtil.manualPage(page, merged);
    }

    @Override
    public ChatAdminSessionInfoVo sessionInfo(ChatAdminSessionInfoBo bo) {
        ChatSession session = requireSession(bo.getSessionId());
        List<ChatSession> peers = loadPeerSessions(session);
        ChatSession latest = peers.stream()
                .max(Comparator.comparing(ChatSession::getLastTime, Comparator.nullsFirst(Comparator.naturalOrder()))
                        .thenComparing(ChatSession::getId, Comparator.nullsFirst(Comparator.naturalOrder())))
                .orElse(session);
        ChatSession earliest = peers.stream()
                .min(Comparator.comparing(ChatSession::getCreateTime, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(ChatSession::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .orElse(session);

        UserEntity user = iUserService.getById(session.getUserId());
        Practitioner practitioner = iPractitionerService.getById(session.getPractitionerId());

        ChatAdminSessionInfoVo vo = new ChatAdminSessionInfoVo();
        vo.setSessionId(latest.getId());
        vo.setOrderId(latest.getOrderId());
        Indent indent = latest.getOrderId() != null ? iIndentService.getById(latest.getOrderId()) : null;
        if (indent != null) {
            vo.setOrderNo(indent.getOrderNo());
        }
        vo.setUserId(session.getUserId());
        vo.setPractitionerId(session.getPractitionerId());
        vo.setLastMsg(latest.getLastMsg());
        vo.setLastTime(latest.getLastTime());
        vo.setUserUnread(peers.stream().mapToInt(s -> safeCount(s.getUserUnread())).sum());
        vo.setPractitionerUnread(peers.stream().mapToInt(s -> safeCount(s.getPractitionerUnread())).sum());
        vo.setCreateTime(earliest.getCreateTime());
        vo.setUpdateTime(latest.getUpdateTime());
        if (user != null) {
            vo.setUserName(StringUtils.defaultIfBlank(user.getUserName(), user.getPhone()));
            vo.setUserPhone(user.getPhone());
        }
        if (practitioner != null) {
            vo.setPractitionerName(practitioner.getName());
        }
        return vo;
    }

    @Override
    public IPage<ChatAdminMessageVo> messagePage(ChatAdminMessagePageBo bo) {
        ChatSession session = requireSession(bo.getSessionId());
        List<Long> sessionIds = loadPeerSessionIds(session);
        Page<ChatMessage> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ChatMessage::getSessionId, sessionIds);
        wrapper.orderByAsc(ChatMessage::getCreateTime);

        UserEntity user = session.getUserId() == null ? null : iUserService.getById(session.getUserId());
        Practitioner practitioner = session.getPractitionerId() == null
                ? null : iPractitionerService.getById(session.getPractitionerId());
        String userName = user == null ? "用户"
                : StringUtils.defaultIfBlank(user.getUserName(),
                StringUtils.defaultIfBlank(user.getPhone(), "用户"));
        String practitionerName = practitioner == null ? "律师"
                : StringUtils.defaultIfBlank(practitioner.getName(), "律师");
        Long practitionerUserId = practitioner == null ? null : practitioner.getUserId();

        IPage<ChatMessage> entityPage = iChatMessageService.page(page, wrapper);
        List<ChatAdminMessageVo> voList = entityPage.getRecords().stream()
                .map(msg -> toMessageVo(msg, session.getUserId(), practitionerUserId, userName, practitionerName))
                .collect(Collectors.toCollection(ArrayList::new));
        return PageUtil.copyPage(entityPage, voList);
    }

    /**
     * 同一用户 + 同一律师合并为一条，保留最近一条消息的会话元数据，创建时间取最早。
     */
    private List<ChatAdminSessionVo> mergePeerSessions(List<ChatAdminSessionVo> sessions) {
        if (CollectionUtils.isEmpty(sessions)) {
            return Collections.emptyList();
        }
        Map<String, ChatAdminSessionVo> merged = new LinkedHashMap<>();
        for (ChatAdminSessionVo vo : sessions) {
            String key = peerMergeKey(vo.getUserId(), vo.getPractitionerId(), vo.getSessionId());
            ChatAdminSessionVo exist = merged.get(key);
            if (exist == null) {
                merged.put(key, vo);
            } else {
                mergePeerSession(exist, vo);
            }
        }
        return new ArrayList<>(merged.values());
    }

    private String peerMergeKey(Long userId, Long practitionerId, Long sessionId) {
        if (userId != null && practitionerId != null) {
            return "u:" + userId + ":p:" + practitionerId;
        }
        return "s:" + sessionId;
    }

    private void mergePeerSession(ChatAdminSessionVo target, ChatAdminSessionVo incoming) {
        boolean incomingNewer = incoming.getLastTime() != null
                && (target.getLastTime() == null || incoming.getLastTime().isAfter(target.getLastTime()));
        if (incomingNewer) {
            target.setSessionId(incoming.getSessionId());
            target.setOrderId(incoming.getOrderId());
            target.setOrderNo(incoming.getOrderNo());
            target.setLastMsg(incoming.getLastMsg());
            target.setLastTime(incoming.getLastTime());
            if (StringUtils.isNotBlank(incoming.getUserName())) {
                target.setUserName(incoming.getUserName());
            }
            if (StringUtils.isNotBlank(incoming.getPractitionerName())) {
                target.setPractitionerName(incoming.getPractitionerName());
            }
        }
        if (incoming.getCreateTime() != null
                && (target.getCreateTime() == null || incoming.getCreateTime().isBefore(target.getCreateTime()))) {
            target.setCreateTime(incoming.getCreateTime());
        }
    }

    private List<ChatSession> loadPeerSessions(ChatSession session) {
        if (session.getUserId() == null || session.getPractitionerId() == null) {
            return Collections.singletonList(session);
        }
        List<ChatSession> list = iChatSessionService.list(new LambdaQueryWrapper<ChatSession>()
                .eq(ChatSession::getUserId, session.getUserId())
                .eq(ChatSession::getPractitionerId, session.getPractitionerId()));
        if (CollectionUtils.isEmpty(list)) {
            return Collections.singletonList(session);
        }
        return list;
    }

    private List<Long> loadPeerSessionIds(ChatSession session) {
        List<Long> ids = loadPeerSessions(session).stream()
                .map(ChatSession::getId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (ids.isEmpty() && session.getId() != null) {
            ids.add(session.getId());
        }
        return ids;
    }

    private List<ChatAdminSessionVo> assembleSessionVoList(List<ChatSession> sessions) {
        if (CollectionUtils.isEmpty(sessions)) {
            return Collections.emptyList();
        }
        List<Long> userIds = sessions.stream().map(ChatSession::getUserId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<Long> practitionerIds = sessions.stream().map(ChatSession::getPractitionerId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, UserEntity> userMap = userIds.isEmpty() ? Collections.emptyMap()
                : iUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u, (a, b) -> a));
        Map<Long, Practitioner> practitionerMap = practitionerIds.isEmpty() ? Collections.emptyMap()
                : iPractitionerService.listByIds(practitionerIds).stream()
                .collect(Collectors.toMap(Practitioner::getId, p -> p, (a, b) -> a));
        List<Long> orderIds = sessions.stream().map(ChatSession::getOrderId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, Indent> indentMap = orderIds.isEmpty() ? Collections.emptyMap()
                : iIndentService.listByIds(orderIds).stream()
                .collect(Collectors.toMap(Indent::getId, i -> i, (a, b) -> a));

        List<ChatAdminSessionVo> result = new ArrayList<>(sessions.size());
        for (ChatSession session : sessions) {
            ChatAdminSessionVo vo = new ChatAdminSessionVo();
            vo.setSessionId(session.getId());
            vo.setOrderId(session.getOrderId());
            Indent indent = indentMap.get(session.getOrderId());
            if (indent != null) {
                vo.setOrderNo(indent.getOrderNo());
            }
            vo.setUserId(session.getUserId());
            vo.setPractitionerId(session.getPractitionerId());
            vo.setLastMsg(session.getLastMsg());
            vo.setLastTime(session.getLastTime());
            vo.setCreateTime(session.getCreateTime());
            UserEntity user = userMap.get(session.getUserId());
            if (user != null) {
                vo.setUserName(StringUtils.defaultIfBlank(user.getUserName(), user.getPhone()));
            }
            Practitioner practitioner = practitionerMap.get(session.getPractitionerId());
            if (practitioner != null) {
                vo.setPractitionerName(practitioner.getName());
            }
            result.add(vo);
        }
        return result;
    }

    private ChatAdminMessageVo toMessageVo(ChatMessage message, Long userId, Long practitionerUserId,
                                           String userName, String practitionerName) {
        ChatAdminMessageVo vo = new ChatAdminMessageVo();
        BeanUtils.copyProperties(message, vo);
        if (Objects.equals(message.getMessageType(), 4) || message.getSenderUserId() == null) {
            vo.setSenderRole(0);
            vo.setSenderRoleText("系统");
            vo.setSenderName("系统");
        } else if (Objects.equals(message.getSenderUserId(), userId)) {
            vo.setSenderRole(1);
            vo.setSenderRoleText("用户");
            vo.setSenderName(userName);
        } else if (practitionerUserId != null
                && Objects.equals(message.getSenderUserId(), practitionerUserId)) {
            vo.setSenderRole(2);
            vo.setSenderRoleText("律师");
            vo.setSenderName(practitionerName);
        } else {
            vo.setSenderRole(0);
            vo.setSenderRoleText("未知");
            vo.setSenderName("-");
        }
        return vo;
    }

    private ChatSession requireSession(Long sessionId) {
        ChatSession session = iChatSessionService.getById(sessionId);
        if (session == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return session;
    }

    private int safeCount(Integer value) {
        return value == null ? 0 : Math.max(value, 0);
    }
}
