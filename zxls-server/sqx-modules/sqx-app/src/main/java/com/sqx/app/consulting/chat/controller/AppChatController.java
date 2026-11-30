package com.sqx.app.consulting.chat.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.consulting.chat.domain.bo.ChatSendBo;
import com.sqx.app.consulting.chat.domain.bo.ChatSessionInfoBo;
import com.sqx.app.consulting.chat.domain.bo.ChatSessionPageBo;
import com.sqx.app.consulting.chat.domain.vo.ChatContentListVo;
import com.sqx.app.consulting.chat.domain.vo.ChatMessageVo;
import com.sqx.app.consulting.chat.domain.vo.ChatSessionInfoVo;
import com.sqx.app.consulting.chat.domain.vo.ChatSessionVo;
import com.sqx.app.consulting.chat.domain.vo.ChatUnreadCountVo;
import com.sqx.app.consulting.chat.service.ChatBizService;
import com.sqx.app.consulting.chat.support.ChatSupport;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 用户端-会话 IM（§4.11）
 */
@Tag(name = "用户端-会话", description = "会话列表/历史/发送/状态/删除")
@RestController
@RequestMapping("/app/chat")
public class AppChatController {

    @Resource
    private ChatBizService chatBizService;

    @Operation(summary = "会话列表")
    @Login
    @PostMapping("sessionPage")
    public Result<IPage<ChatSessionVo>> sessionPage(@RequestBody ChatSessionPageBo bo,
                                                     @RequestAttribute("userId") Long userId) {
        return Result.success(chatBizService.sessionPage(bo, userId));
    }

    @Operation(summary = "会话详情头")
    @Login
    @PostMapping("sessionInfo")
    public Result<ChatSessionInfoVo> sessionInfo(@RequestBody ChatSessionInfoBo bo,
                                                  @RequestAttribute("userId") Long userId) {
        return Result.success(chatBizService.sessionInfo(bo, userId));
    }

    @Operation(summary = "历史消息")
    @Login
    @GetMapping("selectChatContent")
    public Result<ChatContentListVo> selectChatContent(
            @RequestParam(required = false) Long chatConversationId,
            @RequestParam(required = false) Long indentId,
            @RequestParam(required = false) Long orderId,
            @RequestParam(required = false) Long sessionId,
            @RequestParam(required = false) Long page,
            @RequestParam(required = false) Long limit,
            @RequestParam(required = false) Boolean peerAll,
            @RequestAttribute("userId") Long userId) {
        Long conversationId = ChatSupport.resolveConversationId(
                chatConversationId, indentId, orderId, sessionId);
        return Result.success(chatBizService.selectChatContent(conversationId, null, page, limit, userId, peerAll));
    }

    @Operation(summary = "同一人的历次咨询会话")
    @Login
    @GetMapping("peerSessionList")
    public Result<List<ChatSessionVo>> peerSessionList(
            @RequestParam(required = false) Long chatConversationId,
            @RequestParam(required = false) Long indentId,
            @RequestParam(required = false) Long orderId,
            @RequestParam(required = false) Long sessionId,
            @RequestAttribute("userId") Long userId) {
        Long id = ChatSupport.resolveConversationId(
                chatConversationId, indentId, orderId, sessionId);
        return Result.success(chatBizService.peerSessionList(id, userId));
    }

    @Operation(summary = "发送消息")
    @Login
    @PostMapping("send")
    public Result<ChatMessageVo> send(@RequestBody ChatSendBo bo,
                                       @RequestAttribute("userId") Long userId) {
        return Result.success(chatBizService.send(bo, userId));
    }

    @Operation(summary = "查询会话服务状态")
    @Login
    @GetMapping("getChatStatus")
    public Result<Integer> getChatStatus(@RequestParam(required = false) Long chatConversationId,
                                          @RequestParam(required = false) Long indentId,
                                          @RequestParam(required = false) Long orderId,
                                          @RequestParam(required = false) Long sessionId,
                                          @RequestAttribute("userId") Long userId) {
        Long id = ChatSupport.resolveConversationId(
                chatConversationId, indentId, orderId, sessionId);
        return Result.success(chatBizService.getChatStatus(id, userId));
    }

    @Operation(summary = "删除聊天记录")
    @Login
    @GetMapping("delete")
    public Result<Void> delete(@RequestParam(required = false) Long chatConversationId,
                                @RequestParam(required = false) Long indentId,
                                @RequestParam(required = false) Long orderId,
                                @RequestParam(required = false) Long sessionId,
                                @RequestAttribute("userId") Long userId) {
        Long id = ChatSupport.resolveConversationId(
                chatConversationId, indentId, orderId, sessionId);
        chatBizService.delete(id, userId);
        return Result.success();
    }

    @Operation(summary = "未读消息数（用户端/律师端会话 + 系统通知）")
    @Login
    @GetMapping("unreadCount")
    public Result<ChatUnreadCountVo> unreadCount(@RequestAttribute("userId") Long userId) {
        return Result.success(chatBizService.unreadCount(userId));
    }
}
