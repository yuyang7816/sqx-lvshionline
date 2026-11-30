package com.sqx.app.consulting.report.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.consulting.report.domain.bo.ReportAppealBo;
import com.sqx.app.consulting.report.domain.bo.ReportMyPageBo;
import com.sqx.app.consulting.report.domain.bo.ReportPublicPageBo;
import com.sqx.app.consulting.report.domain.bo.ReportSaveBo;
import com.sqx.app.consulting.report.domain.vo.ReportPageVo;
import com.sqx.app.consulting.report.domain.vo.ReportPublicVo;
import com.sqx.app.consulting.report.domain.vo.ReportSaveVo;
import com.sqx.app.consulting.report.service.ReportBizService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Map;

/**
 * 用户端-举报 / 律师申诉
 */
@Tag(name = "用户端-举报", description = "提交举报、我的举报、申诉中心")
@RestController
@RequestMapping("/app/report")
public class AppReportController {

    @Resource
    private ReportBizService reportBizService;

    @Login
    @Operation(summary = "提交举报")
    @PostMapping("save")
    public Result<ReportSaveVo> save(@RequestAttribute("userId") Long userId,
                                       @RequestBody ReportSaveBo bo) {
        return Result.success(reportBizService.save(bo, userId));
    }

    @Login
    @Operation(summary = "我的举报分页")
    @PostMapping("myPage")
    public Result<IPage<ReportPageVo>> myPage(@RequestAttribute("userId") Long userId,
                                                @RequestBody ReportMyPageBo bo) {
        return Result.success(reportBizService.myPage(bo, userId));
    }

    @Login
    @Operation(summary = "申诉中心分页（被投诉列表）")
    @PostMapping("targetPage")
    public Result<IPage<ReportPageVo>> targetPage(@RequestAttribute("userId") Long userId,
                                                    @RequestBody ReportMyPageBo bo) {
        return Result.success(reportBizService.targetPage(bo, userId));
    }

    @Operation(summary = "律师详情-投诉公示")
    @PostMapping("publicPage")
    public Result<IPage<ReportPublicVo>> publicPage(@RequestBody @Validated ReportPublicPageBo bo) {
        return Result.success(reportBizService.publicPage(bo));
    }

    @Login
    @Operation(summary = "申诉中心待处理数量（角标）")
    @PostMapping("appealPendingCount")
    public Result<Map<String, Long>> appealPendingCount(@RequestAttribute("userId") Long userId) {
        return Result.success(Collections.singletonMap("count", reportBizService.appealPendingCount(userId)));
    }

    @Login
    @Operation(summary = "提交申诉")
    @PostMapping("appeal")
    public Result<Void> appeal(@RequestAttribute("userId") Long userId,
                                 @RequestBody @Validated ReportAppealBo bo) {
        reportBizService.appeal(bo, userId);
        return Result.success();
    }
}
