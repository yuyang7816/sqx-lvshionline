package com.sqx.app.consulting.practitioner.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerAuditBo;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerAuditInfoBo;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerAuditPageBo;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerOpsPageBo;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerOpsUpdateBo;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerShelfBo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerAuditVo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerTitleDictGroupVo;
import com.sqx.app.consulting.practitioner.service.PractitionerAdminService;
import com.sqx.app.consulting.practitioner.service.PractitionerCoreService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 管理端-律师管理
 */
@Tag(name = "管理端-律师管理", description = "管理端-律师管理")
@RestController
@RequestMapping("/admin/practitioner")
public class AdminPractitionerController {

    @Resource
    private PractitionerAdminService practitionerAdminService;
    @Resource
    private PractitionerCoreService practitionerCoreService;

    @Operation(summary = "入驻审核分页")
    @PostMapping("page")
    public Result<IPage<PractitionerAuditVo>> page(@RequestBody @Validated PractitionerAuditPageBo bo) {
        return Result.success(practitionerAdminService.page(bo));
    }

    @Operation(summary = "入驻申请详情")
    @PostMapping("info")
    public Result<PractitionerAuditVo> info(@RequestBody @Validated PractitionerAuditInfoBo bo) {
        return Result.success(practitionerAdminService.info(bo));
    }

    @Operation(summary = "入驻审核通过/拒绝")
    @PostMapping("audit")
    public Result<Void> audit(@RequestBody @Validated PractitionerAuditBo bo) {
        practitionerAdminService.audit(bo);
        return Result.success();
    }

    @Operation(summary = "运营分页")
    @PostMapping("opsPage")
    public Result<IPage<PractitionerAuditVo>> opsPage(@RequestBody @Validated PractitionerOpsPageBo bo) {
        return Result.success(practitionerAdminService.opsPage(bo));
    }

    @Operation(summary = "运营资料更新（字段与用户端入驻提交一致）")
    @PostMapping("updateOps")
    public Result<Void> updateOps(@RequestBody @Validated PractitionerOpsUpdateBo bo) {
        practitionerAdminService.updateOps(bo);
        return Result.success();
    }

    @Operation(summary = "上下架")
    @PostMapping("updateShelf")
    public Result<Void> updateShelf(@RequestBody @Validated PractitionerShelfBo bo) {
        practitionerAdminService.updateShelf(bo);
        return Result.success();
    }

    @Operation(summary = "职称字典（与用户端 titleDict 一致）")
    @GetMapping("titleDict")
    public Result<List<PractitionerTitleDictGroupVo>> titleDict() {
        return Result.success(practitionerCoreService.titleDict());
    }
}
