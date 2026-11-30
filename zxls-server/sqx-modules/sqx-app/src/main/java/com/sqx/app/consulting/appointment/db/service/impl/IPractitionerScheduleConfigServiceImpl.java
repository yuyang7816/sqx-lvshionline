package com.sqx.app.consulting.appointment.db.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consulting.appointment.db.mapper.PractitionerScheduleConfigMapper;
import com.sqx.app.consulting.appointment.db.service.IPractitionerScheduleConfigService;
import com.sqx.app.consulting.appointment.domain.entity.PractitionerScheduleConfig;
import org.springframework.stereotype.Service;

/**
 * 律师排班配置 DB 服务实现
 */
@Service
public class IPractitionerScheduleConfigServiceImpl
        extends ServiceImpl<PractitionerScheduleConfigMapper, PractitionerScheduleConfig>
        implements IPractitionerScheduleConfigService {

    @Override
    public PractitionerScheduleConfig getByPractitionerId(Long practitionerId) {
        if (practitionerId == null) {
            return null;
        }
        return getOne(new LambdaQueryWrapper<PractitionerScheduleConfig>()
                .eq(PractitionerScheduleConfig::getPractitionerId, practitionerId)
                .last("LIMIT 1"));
    }
}
