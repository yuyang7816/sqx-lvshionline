package com.sqx.app.consulting.indent.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.indent.domain.bo.IndentAdminForceActionBo;
import com.sqx.app.consulting.indent.domain.bo.IndentAdminInfoBo;
import com.sqx.app.consulting.indent.domain.bo.IndentAdminPageBo;
import com.sqx.app.consulting.indent.domain.bo.IndentAdminRemarkBo;
import com.sqx.app.consulting.indent.domain.bo.IndentAdminSettleBo;
import com.sqx.app.consulting.indent.domain.bo.IndentRefundAuditBo;
import com.sqx.app.consulting.indent.domain.bo.IndentRefundInfoBo;
import com.sqx.app.consulting.indent.domain.bo.IndentRefundPageBo;
import com.sqx.app.consulting.indent.domain.vo.IndentAdminVo;
import com.sqx.app.consulting.indent.domain.vo.IndentRefundAuditVo;
import com.sqx.app.consulting.indent.service.IndentAdminService;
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
 * 管理端-订单管理
 */
@Tag(name = "管理端-订单管理", description = "管理端-订单管理")
@RestController
@RequestMapping("/admin/indent")
public class AdminIndentController {

    @Resource
    private IndentAdminService indentAdminService;

    @Operation(summary = "退款审核分页")
    @PostMapping("refundPage")
    public Result<IPage<IndentRefundAuditVo>> refundPage(@RequestBody @Validated IndentRefundPageBo bo) {
        return Result.success(indentAdminService.refundPage(bo));
    }

    @Operation(summary = "退款审核详情")
    @PostMapping("refundInfo")
    public Result<IndentRefundAuditVo> refundInfo(@RequestBody @Validated IndentRefundInfoBo bo) {
        return Result.success(indentAdminService.refundInfo(bo));
    }

    @Operation(summary = "退款审核通过/拒绝")
    @PostMapping("refundAudit")
    public Result<Void> refundAudit(@RequestBody @Validated IndentRefundAuditBo bo) {
        indentAdminService.refundAudit(bo);
        return Result.success();
    }

    @Operation(summary = "订单全量分页")
    @PostMapping("page")
    public Result<IPage<IndentAdminVo>> page(@RequestBody @Validated IndentAdminPageBo bo) {
        return Result.success(indentAdminService.page(bo));
    }

    @Operation(summary = "订单详情")
    @PostMapping("info")
    public Result<IndentAdminVo> info(@RequestBody @Validated IndentAdminInfoBo bo) {
        return Result.success(indentAdminService.info(bo));
    }

    @Operation(summary = "更新运营备注")
    @PostMapping("updateRemark")
    public Result<Void> updateRemark(@RequestBody @Validated IndentAdminRemarkBo bo) {
        indentAdminService.updateRemark(bo);
        return Result.success();
    }

    @Operation(summary = "强制取消/结束订单")
    @PostMapping("forceAction")
    public Result<Void> forceAction(@RequestBody @Validated IndentAdminForceActionBo bo) {
        indentAdminService.forceAction(bo);
        return Result.success();
    }

    @Operation(summary = "订单补结算")
    @PostMapping("retrySettle")
    public Result<Void> retrySettle(@RequestBody @Validated IndentAdminSettleBo bo) {
        indentAdminService.retrySettle(bo);
        return Result.success();
    }
}
