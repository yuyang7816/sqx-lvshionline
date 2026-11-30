package com.sqx.app.consulting.appointment.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.consulting.appointment.domain.bo.AppointmentChangeTimeBo;
import com.sqx.app.consulting.appointment.domain.bo.AppointmentDayListBo;
import com.sqx.app.consulting.appointment.domain.bo.AppointmentInfoBo;
import com.sqx.app.consulting.appointment.domain.vo.AppointmentDayListVo;
import com.sqx.app.consulting.appointment.domain.vo.AppointmentDaySummaryVo;
import com.sqx.app.consulting.appointment.domain.vo.AppointmentInfoVo;
import com.sqx.app.consulting.appointment.service.AppointmentBizService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 用户端-律师预约工作台（§4.8.2 / §4.10）
 */
@Tag(name = "用户端-预约", description = "律师预约工作台与改期")
@RestController
@RequestMapping("/app/appointment")
public class AppAppointmentController {

    @Resource
    private AppointmentBizService appointmentBizService;

    @Operation(summary = "按日预约汇总")
    @Login
    @GetMapping("daySummary")
    public Result<List<AppointmentDaySummaryVo>> daySummary(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) Integer days,
            @RequestAttribute("userId") Long userId) {
        return Result.success(appointmentBizService.daySummary(startDate, days, userId));
    }

    @Operation(summary = "某日预约列表")
    @Login
    @PostMapping("dayList")
    public Result<AppointmentDayListVo> dayList(@RequestBody @Validated AppointmentDayListBo bo,
                                                @RequestAttribute("userId") Long userId) {
        return Result.success(appointmentBizService.dayList(bo, userId));
    }

    @Operation(summary = "预约详情")
    @Login
    @PostMapping("info")
    public Result<AppointmentInfoVo> info(@RequestBody @Validated AppointmentInfoBo bo,
                                        @RequestAttribute("userId") Long userId) {
        return Result.success(appointmentBizService.info(bo, userId));
    }

    @Operation(summary = "律师改期")
    @Login
    @PostMapping("changeTime")
    public Result<Void> changeTime(@RequestBody @Validated AppointmentChangeTimeBo bo,
                                   @RequestAttribute("userId") Long userId) {
        appointmentBizService.changeTime(bo, userId);
        return Result.success();
    }
}
