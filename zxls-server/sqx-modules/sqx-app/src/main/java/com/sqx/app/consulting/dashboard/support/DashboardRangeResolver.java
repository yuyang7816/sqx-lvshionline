package com.sqx.app.consulting.dashboard.support;

import com.sqx.app.consulting.dashboard.domain.bo.DashboardRangeBo;
import com.sqx.common.core.exception.BizException;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * 看板统一时间范围解析
 */
public final class DashboardRangeResolver {

    public static final String TODAY = "today";
    public static final String YESTERDAY = "yesterday";
    public static final String LAST_7_DAYS = "last7Days";
    public static final String THIS_MONTH = "thisMonth";
    public static final String THIS_YEAR = "thisYear";
    public static final String CUSTOM = "custom";

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private DashboardRangeResolver() {
    }

    public static ResolvedRange resolve(DashboardRangeBo bo) {
        String type = StringUtils.defaultIfBlank(bo == null ? null : bo.getRangeType(), LAST_7_DAYS).trim();
        LocalDate today = LocalDate.now();
        LocalDateTime start;
        LocalDateTime end;
        switch (type) {
            case TODAY:
                start = today.atStartOfDay();
                end = LocalDateTime.of(today, LocalTime.MAX);
                break;
            case YESTERDAY:
                LocalDate y = today.minusDays(1);
                start = y.atStartOfDay();
                end = LocalDateTime.of(y, LocalTime.MAX);
                break;
            case THIS_MONTH:
                start = today.withDayOfMonth(1).atStartOfDay();
                end = LocalDateTime.of(today, LocalTime.MAX);
                break;
            case THIS_YEAR:
                start = today.withDayOfYear(1).atStartOfDay();
                end = LocalDateTime.of(today, LocalTime.MAX);
                break;
            case CUSTOM:
                start = parseStart(bo == null ? null : bo.getStartTime());
                end = parseEnd(bo == null ? null : bo.getEndTime());
                if (start == null || end == null) {
                    throw new BizException("自定义时间范围需填写开始与结束时间");
                }
                if (end.isBefore(start)) {
                    throw new BizException("结束时间不能早于开始时间");
                }
                break;
            case LAST_7_DAYS:
            default:
                start = today.minusDays(6).atStartOfDay();
                end = LocalDateTime.of(today, LocalTime.MAX);
                type = LAST_7_DAYS;
                break;
        }
        return new ResolvedRange(type, start, end, buildDays(start.toLocalDate(), end.toLocalDate()));
    }

    private static List<String> buildDays(LocalDate from, LocalDate to) {
        List<String> days = new ArrayList<>();
        LocalDate cursor = from;
        int guard = 0;
        while (!cursor.isAfter(to) && guard < 400) {
            days.add(cursor.format(DATE));
            cursor = cursor.plusDays(1);
            guard++;
        }
        return days;
    }

    private static LocalDateTime parseStart(String raw) {
        if (StringUtils.isBlank(raw)) {
            return null;
        }
        String v = raw.trim();
        try {
            if (v.length() <= 10) {
                return LocalDate.parse(v, DATE).atStartOfDay();
            }
            return LocalDateTime.parse(v, DATETIME);
        } catch (DateTimeParseException e) {
            throw new BizException("开始时间格式错误");
        }
    }

    private static LocalDateTime parseEnd(String raw) {
        if (StringUtils.isBlank(raw)) {
            return null;
        }
        String v = raw.trim();
        try {
            if (v.length() <= 10) {
                return LocalDateTime.of(LocalDate.parse(v, DATE), LocalTime.MAX);
            }
            return LocalDateTime.parse(v, DATETIME);
        } catch (DateTimeParseException e) {
            throw new BizException("结束时间格式错误");
        }
    }

    public static final class ResolvedRange {
        private final String rangeType;
        private final LocalDateTime start;
        private final LocalDateTime end;
        private final List<String> days;

        public ResolvedRange(String rangeType, LocalDateTime start, LocalDateTime end, List<String> days) {
            this.rangeType = rangeType;
            this.start = start;
            this.end = end;
            this.days = days;
        }

        public String getRangeType() {
            return rangeType;
        }

        public LocalDateTime getStart() {
            return start;
        }

        public LocalDateTime getEnd() {
            return end;
        }

        public List<String> getDays() {
            return days;
        }
    }
}
