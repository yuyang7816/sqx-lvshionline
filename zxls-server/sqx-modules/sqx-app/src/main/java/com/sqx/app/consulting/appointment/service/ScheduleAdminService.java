package com.sqx.app.consulting.appointment.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.appointment.domain.bo.ScheduleConfigInfoBo;
import com.sqx.app.consulting.appointment.domain.bo.ScheduleConfigPageBo;
import com.sqx.app.consulting.appointment.domain.bo.ScheduleConfigSaveBo;
import com.sqx.app.consulting.appointment.domain.vo.ScheduleConfigListVo;
import com.sqx.app.consulting.appointment.domain.vo.ScheduleConfigVo;

/**
 * 管理端排班配置服务（§6）
 */
public interface ScheduleAdminService {

    IPage<ScheduleConfigListVo> page(ScheduleConfigPageBo bo);

    ScheduleConfigVo info(ScheduleConfigInfoBo bo);

    void save(ScheduleConfigSaveBo bo);
}
