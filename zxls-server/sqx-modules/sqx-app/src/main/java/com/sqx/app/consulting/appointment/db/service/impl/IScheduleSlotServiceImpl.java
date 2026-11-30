package com.sqx.app.consulting.appointment.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consulting.appointment.db.mapper.ScheduleSlotMapper;
import com.sqx.app.consulting.appointment.db.service.IScheduleSlotService;
import com.sqx.app.consulting.appointment.domain.entity.ScheduleSlot;
import org.springframework.stereotype.Service;

/**
 * 可约时段 服务实现类
 */
@Service
public class IScheduleSlotServiceImpl extends ServiceImpl<ScheduleSlotMapper, ScheduleSlot> implements IScheduleSlotService {
}
