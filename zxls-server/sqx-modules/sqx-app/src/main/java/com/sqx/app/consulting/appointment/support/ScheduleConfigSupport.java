package com.sqx.app.consulting.appointment.support;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sqx.app.consulting.appointment.domain.bo.ScheduleRestDayBo;
import com.sqx.app.consulting.appointment.domain.entity.PractitionerScheduleConfig;
import com.sqx.app.consulting.appointment.domain.vo.ScheduleRestDayVo;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 排班配置解析与生效规则
 */
public final class ScheduleConfigSupport {

    public static final LocalTime DEFAULT_WORK_START = LocalTime.of(9, 0);
    public static final LocalTime DEFAULT_WORK_END = LocalTime.of(21, 0);
    public static final int DEFAULT_SLOT_MINUTES = 30;
    public static final int STATUS_CUSTOM = 1;
    public static final int STATUS_DEFAULT = 0;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private ScheduleConfigSupport() {
    }

    public static boolean isCustomEnabled(PractitionerScheduleConfig config) {
        return config != null && STATUS_CUSTOM == defaultStatus(config.getStatus());
    }

    public static LocalTime resolveWorkStart(PractitionerScheduleConfig config) {
        if (!isCustomEnabled(config) || config.getWorkStart() == null) {
            return DEFAULT_WORK_START;
        }
        return config.getWorkStart();
    }

    public static LocalTime resolveWorkEnd(PractitionerScheduleConfig config) {
        if (!isCustomEnabled(config) || config.getWorkEnd() == null) {
            return DEFAULT_WORK_END;
        }
        return config.getWorkEnd();
    }

    public static int resolveSlotMinutes(PractitionerScheduleConfig config) {
        if (!isCustomEnabled(config) || config.getSlotMinutes() == null || config.getSlotMinutes() <= 0) {
            return DEFAULT_SLOT_MINUTES;
        }
        return config.getSlotMinutes();
    }

    public static List<ScheduleRestDayVo> parseRestDays(String restSlotsJson) {
        if (StringUtils.isBlank(restSlotsJson)) {
            return Collections.emptyList();
        }
        try {
            List<ScheduleRestDayVo> days = OBJECT_MAPPER.readValue(
                    restSlotsJson, new TypeReference<List<ScheduleRestDayVo>>() {
                    });
            return days == null ? Collections.emptyList() : days;
        } catch (Exception ex) {
            return Collections.emptyList();
        }
    }

    public static String serializeRestDays(List<ScheduleRestDayBo> restDays) {
        if (CollectionUtils.isEmpty(restDays)) {
            return "[]";
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(restDays);
        } catch (Exception ex) {
            return "[]";
        }
    }

    public static Set<LocalDateTime> loadRestStarts(PractitionerScheduleConfig config,
                                                    LocalDateTime rangeStart,
                                                    LocalDateTime rangeEnd) {
        if (!isCustomEnabled(config) || StringUtils.isBlank(config.getRestSlotsJson())) {
            return Collections.emptySet();
        }
        Set<LocalDateTime> restStarts = new HashSet<>();
        for (ScheduleRestDayVo day : parseRestDays(config.getRestSlotsJson())) {
            if (day == null || StringUtils.isBlank(day.getDate()) || CollectionUtils.isEmpty(day.getTimes())) {
                continue;
            }
            LocalDate date;
            try {
                date = LocalDate.parse(day.getDate().trim(), DATE_FMT);
            } catch (Exception ex) {
                continue;
            }
            for (String timeText : day.getTimes()) {
                if (StringUtils.isBlank(timeText)) {
                    continue;
                }
                try {
                    LocalTime time = LocalTime.parse(timeText.trim(), TIME_FMT);
                    LocalDateTime start = LocalDateTime.of(date, time.withSecond(0).withNano(0));
                    if (!start.isBefore(rangeStart) && start.isBefore(rangeEnd)) {
                        restStarts.add(start);
                    }
                } catch (Exception ignored) {
                    // 跳过非法时段
                }
            }
        }
        return restStarts;
    }

    public static int countRestDays(String restSlotsJson) {
        return parseRestDays(restSlotsJson).size();
    }

    public static LocalTime parseTime(String text) {
        return LocalTime.parse(text.trim(), TIME_FMT);
    }

    public static String formatTime(LocalTime time) {
        return time == null ? null : time.format(TIME_FMT);
    }

    public static List<ScheduleRestDayBo> sanitizeRestDays(List<ScheduleRestDayBo> restDays) {
        if (CollectionUtils.isEmpty(restDays)) {
            return Collections.emptyList();
        }
        List<ScheduleRestDayBo> result = new ArrayList<>();
        for (ScheduleRestDayBo day : restDays) {
            if (day == null || StringUtils.isBlank(day.getDate()) || CollectionUtils.isEmpty(day.getTimes())) {
                continue;
            }
            ScheduleRestDayBo item = new ScheduleRestDayBo();
            item.setDate(day.getDate().trim());
            List<String> times = new ArrayList<>();
            for (String time : day.getTimes()) {
                if (StringUtils.isNotBlank(time)) {
                    times.add(time.trim());
                }
            }
            if (!times.isEmpty()) {
                item.setTimes(times);
                result.add(item);
            }
        }
        return result;
    }

    private static int defaultStatus(Integer status) {
        return status == null ? STATUS_CUSTOM : status;
    }
}
