package com.sqx.app.consulting.dashboard.service;

import com.sqx.app.consulting.dashboard.domain.bo.DashboardRangeBo;
import com.sqx.app.consulting.dashboard.domain.vo.AdminDashboardVo;
import com.sqx.app.consulting.dashboard.domain.vo.DashboardBarVo;
import com.sqx.app.consulting.dashboard.domain.vo.DashboardPieVo;
import com.sqx.app.consulting.dashboard.domain.vo.DashboardRankVo;
import com.sqx.app.consulting.dashboard.domain.vo.DashboardSummaryVo;
import com.sqx.app.consulting.dashboard.domain.vo.DashboardTodoVo;
import com.sqx.app.consulting.dashboard.domain.vo.DashboardTrendVo;

public interface AdminDashboardService {

    /** 兼容旧版今日概览 */
    AdminDashboardVo overview();

    DashboardSummaryVo summary(DashboardRangeBo bo);

    DashboardTodoVo todo();

    DashboardTrendVo orderTrend(DashboardRangeBo bo);

    DashboardPieVo orderPie(DashboardRangeBo bo);

    DashboardBarVo userBar(DashboardRangeBo bo);

    DashboardRankVo rankList(DashboardRangeBo bo);
}
