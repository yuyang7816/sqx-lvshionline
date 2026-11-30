package com.sqx.app.consulting.common.state;

import com.sqx.app.consulting.common.enums.OrderStatus;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * 订单状态机：定义 orderStatus 合法流转（§5 全链路时序）
 */
public final class OrderStatusTransition {

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED;

    static {
        Map<OrderStatus, Set<OrderStatus>> map = new EnumMap<>(OrderStatus.class);
        map.put(OrderStatus.UNPAID, EnumSet.of(OrderStatus.PENDING_CONSULT, OrderStatus.CANCELLED));
        map.put(OrderStatus.PENDING_CONSULT, EnumSet.of(
                OrderStatus.CONSULTING, OrderStatus.REFUNDING, OrderStatus.REFUNDED, OrderStatus.CANCELLED));
        map.put(OrderStatus.CONSULTING, EnumSet.of(OrderStatus.PENDING_EVALUATE, OrderStatus.REFUNDING));
        map.put(OrderStatus.PENDING_EVALUATE, EnumSet.of(OrderStatus.COMPLETED));
        map.put(OrderStatus.REFUNDING, EnumSet.of(OrderStatus.REFUNDED));
        map.put(OrderStatus.COMPLETED, EnumSet.noneOf(OrderStatus.class));
        map.put(OrderStatus.CANCELLED, EnumSet.noneOf(OrderStatus.class));
        map.put(OrderStatus.REFUNDED, EnumSet.noneOf(OrderStatus.class));
        ALLOWED = Collections.unmodifiableMap(map);
    }

    private OrderStatusTransition() {
    }

    public static boolean canTransit(OrderStatus from, OrderStatus to) {
        if (from == null || to == null) {
            return false;
        }
        if (from == to) {
            return true;
        }
        Set<OrderStatus> targets = ALLOWED.get(from);
        return targets != null && targets.contains(to);
    }

    public static boolean canTransit(Integer fromCode, Integer toCode) {
        return canTransit(OrderStatus.fromCode(fromCode), OrderStatus.fromCode(toCode));
    }
}
