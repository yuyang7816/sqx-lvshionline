package com.sqx.app.utils;


import com.sqx.app.utils.model.StartAndEndTime;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;

/**
 * @author chengming
 * @since 2025/9/28
 */
public class DateUtil {

    public final static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 业务日界时区（中国） */
    public static final ZoneId BIZ_ZONE = ZoneId.of("Asia/Shanghai");

    /**
     * 获取指定日期的起止日期
     * @param findDate 指定日期
     */
    public static StartAndEndTime getStartAndEndTime(LocalDate findDate) {
        LocalDateTime startTime = LocalDateTime.of(findDate, LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(findDate, LocalTime.MAX);

        StartAndEndTime startAndEndTime = new StartAndEndTime();
        startAndEndTime.setStartTime(startTime);
        startAndEndTime.setEndTime(endTime);
        return startAndEndTime;
    }

    /**
     * 业务时区下「昨天一整天」左闭右开区间：[昨日 00:00:00, 今日 00:00:00)
     */
    public static StartAndEndTime yesterdayHalfOpen() {
        LocalDate today = LocalDate.now(BIZ_ZONE);
        LocalDate yesterday = today.minusDays(1);
        StartAndEndTime startAndEndTime = new StartAndEndTime();
        startAndEndTime.setStartTime(yesterday.atStartOfDay());
        startAndEndTime.setEndTime(today.atStartOfDay());
        return startAndEndTime;
    }

    /**
     * 获取今日起止日期
     */
    public static StartAndEndTime today() {
        LocalDateTime startTime = LocalDateTime.of(LocalDate.now(BIZ_ZONE), LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(LocalDate.now(BIZ_ZONE), LocalTime.MAX);

        StartAndEndTime startAndEndTime = new StartAndEndTime();
        startAndEndTime.setStartTime(startTime);
        startAndEndTime.setEndTime(endTime);
        return startAndEndTime;
    }

    /**
     *  获取当月起止日期
     */
    public static StartAndEndTime month() {
        LocalDateTime now = LocalDateTime.now(BIZ_ZONE);

        LocalDateTime startTime = now.with(TemporalAdjusters.firstDayOfMonth())
                .toLocalDate()
                .atStartOfDay();

        LocalDateTime endTime = now.with(TemporalAdjusters.lastDayOfMonth())
                .toLocalDate()
                .atTime(23, 59, 59, 999_999_999);

        StartAndEndTime startAndEndTime = new StartAndEndTime();
        startAndEndTime.setStartTime(startTime);
        startAndEndTime.setEndTime(endTime);
        return startAndEndTime;
    }

    /**
     * 当年起止日期
     */
    public static StartAndEndTime year() {
        LocalDateTime now = LocalDateTime.now(BIZ_ZONE);
        LocalDateTime startTime = now.with(TemporalAdjusters.firstDayOfYear())
                .toLocalDate()
                .atStartOfDay();

        LocalDateTime endTime = now.with(TemporalAdjusters.lastDayOfYear())
                .toLocalDate()
                .atTime(23, 59, 59, 999_999_999);

        StartAndEndTime startAndEndTime = new StartAndEndTime();
        startAndEndTime.setStartTime(startTime);
        startAndEndTime.setEndTime(endTime);
        return startAndEndTime;
    }

    public static String now() {
        return LocalDateTime.now(BIZ_ZONE).format(formatter);
    }
}
