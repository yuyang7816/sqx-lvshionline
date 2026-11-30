package com.sqx.app.consulting.appointment.service;

import com.sqx.app.consulting.appointment.domain.bo.AppointmentChangeTimeBo;
import com.sqx.app.consulting.appointment.domain.bo.AppointmentDayListBo;
import com.sqx.app.consulting.appointment.domain.bo.AppointmentInfoBo;
import com.sqx.app.consulting.appointment.domain.vo.AppointmentDayListVo;
import com.sqx.app.consulting.appointment.domain.vo.AppointmentDaySummaryVo;
import com.sqx.app.consulting.appointment.domain.vo.AppointmentInfoVo;

import java.util.List;

/**
 * 预约工作台业务（§4.8.2 / §4.10）
 */
public interface AppointmentBizService {

    List<AppointmentDaySummaryVo> daySummary(String startDate, Integer days, Long userId);

    AppointmentDayListVo dayList(AppointmentDayListBo bo, Long userId);

    AppointmentInfoVo info(AppointmentInfoBo bo, Long userId);

    void changeTime(AppointmentChangeTimeBo bo, Long userId);
}
