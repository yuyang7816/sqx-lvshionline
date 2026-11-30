package com.sqx.app.consulting.appointment.db.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.app.consulting.appointment.domain.entity.PractitionerScheduleConfig;

/**
 * 律师排班配置 DB 服务
 */
public interface IPractitionerScheduleConfigService extends IService<PractitionerScheduleConfig> {

    PractitionerScheduleConfig getByPractitionerId(Long practitionerId);
}
