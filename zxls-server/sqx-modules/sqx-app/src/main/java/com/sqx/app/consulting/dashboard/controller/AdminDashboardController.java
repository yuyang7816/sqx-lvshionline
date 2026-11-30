package com.sqx.app.consulting.dashboard.controller;

import com.sqx.app.consulting.dashboard.domain.bo.DashboardRangeBo;
import com.sqx.app.consulting.dashboard.domain.vo.AdminDashboardVo;
import com.sqx.app.consulting.dashboard.domain.vo.DashboardBarVo;
import com.sqx.app.consulting.dashboard.domain.vo.DashboardPieVo;
import com.sqx.app.consulting.dashboard.domain.vo.DashboardRankVo;
import com.sqx.app.consulting.dashboard.domain.vo.DashboardSummaryVo;
import com.sqx.app.consulting.dashboard.domain.vo.DashboardTodoVo;
import com.sqx.app.consulting.dashboard.domain.vo.DashboardTrendVo;
import com.sqx.app.consulting.dashboard.service.AdminDashboardService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 管理端-经营看板（分模块统计）
 */
@Tag(name = "管理端-经营看板", description = "管理端-经营看板")
@RestController
@RequestMapping("/admin/dashboard")
public class AdminDashboardController {

    @Resource
    private AdminDashboardService adminDashboardService;

    @Operation(summary = "经营概览（兼容旧接口，固定今日）")
    @GetMapping("overview")
    public Result<AdminDashboardVo> overview() {
        return Result.success(adminDashboardService.overview());
    }

    @Operation(summary = "KPI 汇总（分模块）")
    @PostMapping("summary")
    public Result<DashboardSummaryVo> summary(@RequestBody(required = false) DashboardRangeBo bo) {
        return Result.success(adminDashboardService.summary(bo == null ? new DashboardRangeBo() : bo));
    }

    @Operation(summary = "待办事项（分模块，实时）")
    @PostMapping("todo")
    public Result<DashboardTodoVo> todo() {
        return Result.success(adminDashboardService.todo());
    }

    @Operation(summary = "成交趋势折线图（分模块）")
    @PostMapping("orderTrend")
    public Result<DashboardTrendVo> orderTrend(@RequestBody(required = false) DashboardRangeBo bo) {
        return Result.success(adminDashboardService.orderTrend(bo == null ? new DashboardRangeBo() : bo));
    }

    @Operation(summary = "订单状态饼图（分模块）")
    @PostMapping("orderPie")
    public Result<DashboardPieVo> orderPie(@RequestBody(required = false) DashboardRangeBo bo) {
        return Result.success(adminDashboardService.orderPie(bo == null ? new DashboardRangeBo() : bo));
    }

    @Operation(summary = "用户增长柱状图（分模块）")
    @PostMapping("userBar")
    public Result<DashboardBarVo> userBar(@RequestBody(required = false) DashboardRangeBo bo) {
        return Result.success(adminDashboardService.userBar(bo == null ? new DashboardRangeBo() : bo));
    }

    @Operation(summary = "排行列表（分模块）")
    @PostMapping("rankList")
    public Result<DashboardRankVo> rankList(@RequestBody(required = false) DashboardRangeBo bo) {
        return Result.success(adminDashboardService.rankList(bo == null ? new DashboardRangeBo() : bo));
    }
}
