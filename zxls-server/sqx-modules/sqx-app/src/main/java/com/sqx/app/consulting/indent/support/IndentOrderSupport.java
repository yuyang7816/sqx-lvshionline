package com.sqx.app.consulting.indent.support;

import com.sqx.app.consulting.common.enums.ConsultType;
import com.sqx.app.consulting.common.enums.OrderStatus;
import com.sqx.app.consulting.indent.domain.entity.Indent;
import com.sqx.app.consulting.indent.domain.vo.IndentCardVo;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import com.sqx.app.consulting.practitioner.support.PhoneMaskUtil;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 订单运营展示辅助（电话号/按钮/文案）
 */
public final class IndentOrderSupport {

    /** 会话默认可持续小时数（与 msgInfo effectiveTime 一致） */
    public static final int DEFAULT_EFFECTIVE_HOURS = 24;

    private IndentOrderSupport() {
    }

    public static Long resolveOrderId(Long orderId, Long indentId) {
        return orderId != null ? orderId : indentId;
    }

    public static String orderStatusText(Integer status) {
        OrderStatus item = OrderStatus.fromCode(status);
        return item == null ? "" : item.getDesc();
    }

    public static String consultTypeText(Integer consultType) {
        ConsultType item = ConsultType.fromCode(consultType);
        return item == null ? "" : item.getDesc();
    }

    public static String statusColor(Integer status) {
        if (status == null) {
            return "#666666";
        }
        switch (status) {
            case 0:
                return "#FF5722";
            case 1:
                return "#267DFA";
            case 2:
                return "#01C3C5";
            case 3:
                return "#FF9800";
            case 4:
                return "#01C3C5";
            case 6:
                return "#E91E63";
            default:
                return "#999999";
        }
    }

    /** 评价星级文案（律师已咨询列表） */
    public static String satisfactionText(Integer star) {
        if (star == null) {
            return "待评价";
        }
        switch (star) {
            case 1:
                return "非常差";
            case 2:
                return "差";
            case 3:
                return "一般";
            case 4:
                return "满意";
            case 5:
                return "非常满意";
            default:
                return "已评价";
        }
    }

    public static String satisfactionColor(Integer star) {
        if (star == null) {
            return "#FF9800";
        }
        if (star >= 5) {
            return "#01C3C5";
        }
        if (star >= 4) {
            return "#267DFA";
        }
        if (star >= 3) {
            return "#FF9800";
        }
        return "#FF5722";
    }

    /**
     * 电话单且待咨询/咨询中时返回完整号码
     */
    public static void fillPhoneFields(IndentCardVo vo, Indent indent, Practitioner practitioner) {
        if (practitioner == null || !Objects.equals(indent.getConsultType(), ConsultType.PHONE.getCode())) {
            return;
        }
        String phone = practitioner.getPhone();
        vo.setPhoneMask(PhoneMaskUtil.mask(phone));
        if (phone != null && isPhoneVisibleStatus(indent.getOrderStatus())) {
            vo.setPhoneNumber(phone);
        }
    }

    public static void fillPhoneFieldsForInfo(com.sqx.app.consulting.indent.domain.vo.IndentInfoVo vo,
                                               Indent indent, Practitioner practitioner,
                                               com.sqx.app.base.user.domain.entity.UserEntity patientUser,
                                               boolean asPractitioner) {
        if (!Objects.equals(indent.getConsultType(), ConsultType.PHONE.getCode())) {
            return;
        }
        String phone = asPractitioner
                ? (patientUser == null ? null : patientUser.getPhone())
                : (practitioner == null ? null : practitioner.getPhone());
        vo.setPhoneMask(PhoneMaskUtil.mask(phone));
        if (phone != null && isPhoneVisibleStatus(indent.getOrderStatus())) {
            vo.setPhoneNumber(phone);
        }
    }

    public static boolean isPhoneVisibleStatus(Integer orderStatus) {
        return Objects.equals(orderStatus, OrderStatus.PENDING_CONSULT.getCode())
                || Objects.equals(orderStatus, OrderStatus.CONSULTING.getCode());
    }

    public static List<String> resolveUserButtons(Integer orderStatus) {
        List<String> buttons = new ArrayList<>();
        if (Objects.equals(orderStatus, OrderStatus.UNPAID.getCode())) {
            buttons.add("pay");
            buttons.add("cancel");
        } else if (Objects.equals(orderStatus, OrderStatus.PENDING_CONSULT.getCode())) {
            buttons.add("refund");
        } else if (Objects.equals(orderStatus, OrderStatus.CONSULTING.getCode())) {
            buttons.add("finish");
        } else if (Objects.equals(orderStatus, OrderStatus.PENDING_EVALUATE.getCode())) {
            buttons.add("evaluate");
        }
        return buttons;
    }

    public static String abbreviateDescription(String description) {
        if (StringUtils.isBlank(description)) {
            return "";
        }
        String trimmed = description.trim();
        return trimmed.length() <= 80 ? trimmed : trimmed.substring(0, 80) + "...";
    }
}
