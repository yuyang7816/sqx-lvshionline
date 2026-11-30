package com.sqx.app.consulting.appointment.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consulting.appointment.db.mapper.AppointmentChangeLogMapper;
import com.sqx.app.consulting.appointment.db.service.IAppointmentChangeLogService;
import com.sqx.app.consulting.appointment.domain.entity.AppointmentChangeLog;
import org.springframework.stereotype.Service;

/**
 * 预约改期日志 服务实现类
 */
@Service
public class IAppointmentChangeLogServiceImpl
        extends ServiceImpl<AppointmentChangeLogMapper, AppointmentChangeLog>
        implements IAppointmentChangeLogService {
}
