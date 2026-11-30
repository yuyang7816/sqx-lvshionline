package com.sqx.app.consulting.appointment.support;

import com.sqx.app.consulting.common.enums.OrderStatus;
import com.sqx.app.consulting.indent.domain.entity.Indent;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

/**
 * 律师预约工作台展示辅助（§4.10）
 */
public final class AppointmentWorkbenchSupport {

    private static final DateTimeFormatter MONTH_DAY_FMT = DateTimeFormatter.ofPattern("M月d日");

    /** 支付成功后在工作台可见的订单状态 */
    public static final List<Integer> VISIBLE_STATUSES = Arrays.asList(
            OrderStatus.PENDING_CONSULT.getCode(),
            OrderStatus.CONSULTING.getCode()
    );

    private AppointmentWorkbenchSupport() {
    }

    /**
     * 预约展示时间：有 appointTime 用预约时间，否则用下单时间（图文单）
     */
    public static LocalDateTime resolveEffectiveAppointTime(Indent indent) {
        if (indent == null) {
            return null;
        }
        return indent.getAppointTime() != null ? indent.getAppointTime() : indent.getCreateTime();
    }

    public static boolean isOnDate(Indent indent, LocalDate date) {
        LocalDateTime effective = resolveEffectiveAppointTime(indent);
        return effective != null && effective.toLocalDate().equals(date);
    }

    public static String buildSummaryTitle(LocalDate date, LocalDate today) {
        if (date.equals(today)) {
            return "今日预约咨询";
        }
        if (date.equals(today.plusDays(1))) {
            return "明日预约咨询";
        }
        return date.format(MONTH_DAY_FMT) + "预约咨询";
    }

    public static long computeLeftMinutes(LocalDateTime now, LocalDateTime appointTime) {
        if (appointTime == null || !appointTime.isAfter(now)) {
            return 0L;
        }
        return Duration.between(now, appointTime).toMinutes();
    }

    public static String formatLeftText(long minutes) {
        return formatLeftText(minutes, null);
    }

    public static String formatLeftText(long minutes, Integer orderStatus) {
        if (OrderStatus.CONSULTING.getCode().equals(orderStatus)) {
            return "咨询中";
        }
        if (minutes <= 0) {
            return "可开始";
        }
        if (minutes < 60) {
            return minutes + "min";
        }
        long hours = minutes / 60;
        long remainMin = minutes % 60;
        if (remainMin == 0) {
            return hours + "h";
        }
        return hours + "h" + remainMin + "min";
    }
}
