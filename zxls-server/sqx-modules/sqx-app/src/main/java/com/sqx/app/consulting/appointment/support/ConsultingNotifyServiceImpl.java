package com.sqx.app.consulting.appointment.support;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 系统消息通知实现（改期等）
 */
@Service
public class ConsultingNotifyServiceImpl implements ConsultingNotifyService {

    private static final Logger log = LoggerFactory.getLogger(ConsultingNotifyServiceImpl.class);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Override
    public void notifyAppointmentReschedule(Long userId, String practitionerName, LocalDateTime newAppointTime) {
        String timeText = newAppointTime == null ? "" : newAppointTime.format(FMT);
        String content = String.format("律师%s已将您的预约时间调整为%s，请留意。", practitionerName, timeText);
        log.info("系统消息 userId={} title=预约改期 content={}", userId, content);
    }
}
