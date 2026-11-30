package com.sqx.app.consulting.evaluate.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.evaluate.domain.bo.EvaluateAdminInfoBo;
import com.sqx.app.consulting.evaluate.domain.bo.EvaluateAdminPageBo;
import com.sqx.app.consulting.evaluate.domain.bo.EvaluateAdminVisibleBo;
import com.sqx.app.consulting.evaluate.domain.vo.EvaluateAdminVo;
import com.sqx.app.consulting.evaluate.service.EvaluateAdminService;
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
 * 管理端-评价管理
 */
@Tag(name = "管理端-评价管理", description = "管理端-评价管理")
@RestController
@RequestMapping("/admin/evaluate")
public class AdminEvaluateController {

    @Resource
    private EvaluateAdminService evaluateAdminService;

    @Operation(summary = "评价分页")
    @PostMapping("page")
    public Result<IPage<EvaluateAdminVo>> page(@RequestBody @Validated EvaluateAdminPageBo bo) {
        return Result.success(evaluateAdminService.page(bo));
    }

    @Operation(summary = "评价详情")
    @PostMapping("info")
    public Result<EvaluateAdminVo> info(@RequestBody @Validated EvaluateAdminInfoBo bo) {
        return Result.success(evaluateAdminService.info(bo));
    }

    @Operation(summary = "更新可见性")
    @PostMapping("updateVisible")
    public Result<Void> updateVisible(@RequestBody @Validated EvaluateAdminVisibleBo bo) {
        evaluateAdminService.updateVisible(bo);
        return Result.success();
    }
}
