package com.sqx.app.consulting.appointment.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.appointment.domain.bo.ScheduleConfigInfoBo;
import com.sqx.app.consulting.appointment.domain.bo.ScheduleConfigPageBo;
import com.sqx.app.consulting.appointment.domain.bo.ScheduleConfigSaveBo;
import com.sqx.app.consulting.appointment.domain.vo.ScheduleConfigListVo;
import com.sqx.app.consulting.appointment.domain.vo.ScheduleConfigVo;
import com.sqx.app.consulting.appointment.service.ScheduleAdminService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 管理端-律师排班配置（§6）
 */
@Tag(name = "管理端-律师排班配置", description = "配置工作时段与休息时段，影响 available")
@RestController
@RequestMapping("/admin/practitioner/schedule")
public class AdminPractitionerScheduleController {

    @Resource
    private ScheduleAdminService scheduleAdminService;

    @Operation(summary = "排班配置分页")
    @PostMapping("page")
    public Result<IPage<ScheduleConfigListVo>> page(@RequestBody @Validated ScheduleConfigPageBo bo) {
        return Result.success(scheduleAdminService.page(bo));
    }

    @Operation(summary = "排班配置详情")
    @PostMapping("info")
    public Result<ScheduleConfigVo> info(@RequestBody @Validated ScheduleConfigInfoBo bo) {
        return Result.success(scheduleAdminService.info(bo));
    }

    @Operation(summary = "保存排班配置")
    @PostMapping("save")
    public Result<Void> save(@RequestBody @Validated ScheduleConfigSaveBo bo) {
        scheduleAdminService.save(bo);
        return Result.success();
    }
}
