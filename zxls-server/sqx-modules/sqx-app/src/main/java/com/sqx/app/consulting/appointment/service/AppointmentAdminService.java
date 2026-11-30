package com.sqx.app.consulting.appointment.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.appointment.domain.bo.AppointmentAdminChangeTimeBo;
import com.sqx.app.consulting.appointment.domain.bo.AppointmentAdminPageBo;
import com.sqx.app.consulting.appointment.domain.bo.AppointmentChangeLogPageBo;
import com.sqx.app.consulting.appointment.domain.vo.AppointmentAdminVo;
import com.sqx.app.consulting.appointment.domain.vo.AppointmentChangeLogVo;

/**
 * 管理端预约总览服务
 */
public interface AppointmentAdminService {

    IPage<AppointmentAdminVo> page(AppointmentAdminPageBo bo);

    IPage<AppointmentChangeLogVo> changeLogPage(AppointmentChangeLogPageBo bo);

    void adminChangeTime(AppointmentAdminChangeTimeBo bo);
}
