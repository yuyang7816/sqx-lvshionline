package com.sqx.app.consulting.appointment.support;

import com.sqx.app.consulting.appointment.domain.entity.PractitionerScheduleConfig;
import com.sqx.app.consulting.appointment.domain.vo.ScheduleDayVo;
import com.sqx.app.consulting.appointment.domain.vo.ScheduleSlotVo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * 默认排班时段生成（9:00-21:00，30 分钟一档）
 */
public final class ScheduleSlotGenerator {

    private static final LocalTime WORK_START = LocalTime.of(9, 0);
    private static final LocalTime WORK_END = LocalTime.of(21, 0);
    private static final int SLOT_MINUTES = 30;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter MONTH_DAY_FMT = DateTimeFormatter.ofPattern("M月d日");

    private ScheduleSlotGenerator() {
    }

    public static List<LocalDate> resolveDates(List<String> dates, String startDate, String endDate, Integer days) {
        if (dates != null && !dates.isEmpty()) {
            List<LocalDate> result = new ArrayList<>(dates.size());
            for (String item : dates) {
                if (item != null && !item.trim().isEmpty()) {
                    result.add(LocalDate.parse(item.trim(), DATE_FMT));
                }
            }
            return result;
        }
        LocalDate start;
        if (startDate != null && !startDate.trim().isEmpty()) {
            start = LocalDate.parse(startDate.trim(), DATE_FMT);
        } else {
            start = LocalDate.now();
        }
        int dayCount = days != null && days > 0 ? days : 3;
        if (endDate != null && !endDate.trim().isEmpty()) {
            LocalDate end = LocalDate.parse(endDate.trim(), DATE_FMT);
            List<LocalDate> result = new ArrayList<>();
            for (LocalDate cursor = start; !cursor.isAfter(end); cursor = cursor.plusDays(1)) {
                result.add(cursor);
            }
            return result;
        }
        List<LocalDate> result = new ArrayList<>(dayCount);
        for (int i = 0; i < dayCount; i++) {
            result.add(start.plusDays(i));
        }
        return result;
    }

    public static String buildDateLabel(LocalDate date, LocalDate today) {
        if (date.equals(today)) {
            return "今天";
        }
        if (date.equals(today.plusDays(1))) {
            return "明天";
        }
        if (date.equals(today.plusDays(2))) {
            return "后天";
        }
        return date.format(MONTH_DAY_FMT);
    }

    public static List<LocalDateTime> generateSlotStarts(LocalDate date) {
        return generateSlotStarts(date, WORK_START, WORK_END, SLOT_MINUTES);
    }

    public static List<LocalDateTime> generateSlotStarts(LocalDate date, LocalTime workStart,
                                                         LocalTime workEnd, int slotMinutes) {
        List<LocalDateTime> starts = new ArrayList<>();
        LocalDateTime cursor = LocalDateTime.of(date, workStart);
        LocalDateTime endBoundary = LocalDateTime.of(date, workEnd);
        int step = slotMinutes > 0 ? slotMinutes : SLOT_MINUTES;
        while (cursor.isBefore(endBoundary)) {
            starts.add(cursor);
            cursor = cursor.plusMinutes(step);
        }
        return starts;
    }

    public static ScheduleDayVo buildDayVo(LocalDate date, LocalDate today, LocalDateTime now,
                                           Set<LocalDateTime> occupiedStarts) {
        return buildDayVo(date, today, now, occupiedStarts, null);
    }

    public static ScheduleDayVo buildDayVo(LocalDate date, LocalDate today, LocalDateTime now,
                                           Set<LocalDateTime> occupiedStarts,
                                           PractitionerScheduleConfig config) {
        LocalTime workStart = ScheduleConfigSupport.resolveWorkStart(config);
        LocalTime workEnd = ScheduleConfigSupport.resolveWorkEnd(config);
        int slotMinutes = ScheduleConfigSupport.resolveSlotMinutes(config);

        ScheduleDayVo dayVo = new ScheduleDayVo();
        dayVo.setDate(date.format(DATE_FMT));
        dayVo.setDateLabel(buildDateLabel(date, today));
        List<ScheduleSlotVo> slots = new ArrayList<>();
        for (LocalDateTime start : generateSlotStarts(date, workStart, workEnd, slotMinutes)) {
            ScheduleSlotVo slotVo = new ScheduleSlotVo();
            slotVo.setStartTime(start);
            slotVo.setTime(start.format(TIME_FMT));
            boolean enabled = start.isAfter(now) && !occupiedStarts.contains(start);
            slotVo.setEnabled(enabled);
            slots.add(slotVo);
        }
        dayVo.setSlots(slots);
        return dayVo;
    }

    public static LocalDateTime normalizeSlotStart(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        LocalDate date = dateTime.toLocalDate();
        LocalTime time = dateTime.toLocalTime();
        int minute = time.getMinute();
        int normalizedMinute = minute < 30 ? 0 : 30;
        if (minute % 30 != 0) {
            time = LocalTime.of(time.getHour(), normalizedMinute);
        }
        return LocalDateTime.of(date, time.withSecond(0).withNano(0));
    }

    public static List<LocalDateTime> emptyIfNull(Set<LocalDateTime> set) {
        return set == null ? Collections.emptyList() : new ArrayList<>(set);
    }
}
