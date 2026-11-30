package com.sqx.app.consulting.report.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.report.domain.bo.ReportAppealAuditBo;
import com.sqx.app.consulting.report.domain.bo.ReportAuditBo;
import com.sqx.app.consulting.report.domain.bo.ReportInfoBo;
import com.sqx.app.consulting.report.domain.bo.ReportPageBo;
import com.sqx.app.consulting.report.domain.vo.ReportAdminVo;
import com.sqx.app.consulting.report.service.ReportAdminService;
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
 * 管理端-举报处理（§6）
 */
@Tag(name = "管理端-举报处理", description = "举报分页与审核")
@RestController
@RequestMapping("/admin/report")
public class AdminReportController {

    @Resource
    private ReportAdminService reportAdminService;

    @Operation(summary = "举报分页")
    @PostMapping("page")
    public Result<IPage<ReportAdminVo>> page(@RequestBody @Validated ReportPageBo bo) {
        return Result.success(reportAdminService.page(bo));
    }

    @Operation(summary = "举报详情")
    @PostMapping("info")
    public Result<ReportAdminVo> info(@RequestBody @Validated ReportInfoBo bo) {
        return Result.success(reportAdminService.info(bo));
    }

    @Operation(summary = "举报审核")
    @PostMapping("audit")
    public Result<Void> audit(@RequestBody @Validated ReportAuditBo bo) {
        reportAdminService.audit(bo);
        return Result.success();
    }

    @Operation(summary = "申诉审核")
    @PostMapping("appealAudit")
    public Result<Void> appealAudit(@RequestBody @Validated ReportAppealAuditBo bo) {
        reportAdminService.appealAudit(bo);
        return Result.success();
    }
}
