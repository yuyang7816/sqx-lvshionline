package com.sqx.app.consulting.appointment.support;

import java.time.LocalDateTime;

/**
 * 咨询业务系统消息通知
 */
public interface ConsultingNotifyService {

    /**
     * 改期通知用户
     */
    void notifyAppointmentReschedule(Long userId, String practitionerName, LocalDateTime newAppointTime);
}
