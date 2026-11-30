package com.sqx.app.consulting.appointment.controller;

import com.sqx.app.consulting.appointment.domain.bo.ScheduleAvailableBo;
import com.sqx.app.consulting.appointment.domain.vo.ScheduleDayVo;
import com.sqx.app.consulting.appointment.service.ScheduleBizService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 用户端-律师可约时段（§4.8.1）
 */
@Tag(name = "用户端-可约时段", description = "律师可预约时段")
@RestController
@RequestMapping("/app/practitioner/schedule")
public class AppPractitionerScheduleController {

    @Resource
    private ScheduleBizService scheduleBizService;

    @Operation(summary = "可预约时段")
    @PostMapping("available")
    public Result<List<ScheduleDayVo>> available(@RequestBody @Validated ScheduleAvailableBo bo) {
        return Result.success(scheduleBizService.available(bo));
    }
}
