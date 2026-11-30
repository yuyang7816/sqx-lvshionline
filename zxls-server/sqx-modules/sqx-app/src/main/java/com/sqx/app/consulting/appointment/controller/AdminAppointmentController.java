package com.sqx.app.consulting.appointment.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.appointment.domain.bo.AppointmentAdminChangeTimeBo;
import com.sqx.app.consulting.appointment.domain.bo.AppointmentAdminPageBo;
import com.sqx.app.consulting.appointment.domain.bo.AppointmentChangeLogPageBo;
import com.sqx.app.consulting.appointment.domain.vo.AppointmentAdminVo;
import com.sqx.app.consulting.appointment.domain.vo.AppointmentChangeLogVo;
import com.sqx.app.consulting.appointment.service.AppointmentAdminService;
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
 * 管理端-预约总览
 */
@Tag(name = "管理端-预约总览", description = "管理端-预约总览")
@RestController
@RequestMapping("/admin/appointment")
public class AdminAppointmentController {

    @Resource
    private AppointmentAdminService appointmentAdminService;

    @Operation(summary = "预约分页")
    @PostMapping("page")
    public Result<IPage<AppointmentAdminVo>> page(@RequestBody @Validated AppointmentAdminPageBo bo) {
        return Result.success(appointmentAdminService.page(bo));
    }

    @Operation(summary = "改期日志分页")
    @PostMapping("changeLogPage")
    public Result<IPage<AppointmentChangeLogVo>> changeLogPage(
            @RequestBody @Validated AppointmentChangeLogPageBo bo) {
        return Result.success(appointmentAdminService.changeLogPage(bo));
    }

    @Operation(summary = "管理端改期")
    @PostMapping("adminChangeTime")
    public Result<Void> adminChangeTime(@RequestBody @Validated AppointmentAdminChangeTimeBo bo) {
        appointmentAdminService.adminChangeTime(bo);
        return Result.success();
    }
}
