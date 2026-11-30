package com.sqx.app.consulting.chat.support;

import com.sqx.app.consulting.common.enums.OrderStatus;
import com.sqx.app.consulting.indent.support.IndentOrderSupport;

/**
 * 会话 IM 辅助（状态/ID 解析）
 */
public final class ChatSupport {

    private ChatSupport() {
    }

    /**
     * 解析订单/会话 ID（chatConversationId / indentId / orderId 兼容）
     */
    public static Long resolveConversationId(Long chatConversationId, Long indentId, Long orderId, Long sessionId) {
        if (chatConversationId != null) {
            return chatConversationId;
        }
        if (indentId != null) {
            return indentId;
        }
        if (orderId != null) {
            return orderId;
        }
        return sessionId;
    }

    /**
     * 会话服务是否进行中（与 getChatStatus=1 一致）
     */
    public static boolean isChatActive(Integer orderStatus) {
        return OrderStatus.PENDING_CONSULT.getCode().equals(orderStatus)
                || OrderStatus.CONSULTING.getCode().equals(orderStatus);
    }

    /**
     * getChatStatus 返回值：1 进行中 / 0 已结束
     */
    public static int chatStatusValue(Integer orderStatus) {
        return isChatActive(orderStatus) ? 1 : 0;
    }

    /**
     * 摘要截断
     */
    public static String lastMsgText(Integer messageType, String content) {
        if (messageType != null) {
            if (messageType == 2) {
                if (isVideoUrl(content)) {
                    return "[视频]";
                }
                return "[图片]";
            }
            if (messageType == 3) {
                return "[语音]";
            }
        }
        return abbreviateContent(content);
    }

    public static String abbreviateContent(String content) {
        return IndentOrderSupport.abbreviateDescription(content);
    }

    public static boolean isVideoUrl(String content) {
        if (content == null) {
            return false;
        }
        String lower = content.toLowerCase();
        return lower.contains(".mp4") || lower.contains(".mov") || lower.contains(".webm") || lower.contains(".m4v");
    }

    /**
     * 用户侧是否隐藏
     */
    public static boolean isHiddenForUser(Integer userHidden) {
        return userHidden != null && userHidden == 1;
    }

    /**
     * 律师侧是否隐藏
     */
    public static boolean isHiddenForPractitioner(Integer practitionerHidden) {
        return practitionerHidden != null && practitionerHidden == 1;
    }
}
