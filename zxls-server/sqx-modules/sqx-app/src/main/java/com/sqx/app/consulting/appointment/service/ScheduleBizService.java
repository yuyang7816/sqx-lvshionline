package com.sqx.app.consulting.appointment.service;

import com.sqx.app.consulting.appointment.domain.bo.ScheduleAvailableBo;
import com.sqx.app.consulting.appointment.domain.vo.ScheduleDayVo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * 可约时段业务（§4.8.1）
 */
public interface ScheduleBizService {

    List<ScheduleDayVo> available(ScheduleAvailableBo bo);

    /**
     * 加载已被预约/锁定的时段起点（供改期冲突检测复用）
     */
    Set<LocalDateTime> loadOccupiedStarts(Long practitionerId, LocalDateTime rangeStart, LocalDateTime rangeEnd);
}
