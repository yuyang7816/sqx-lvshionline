package com.sqx.app.consulting.prescription.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.prescription.domain.bo.PrescriptionAdminInfoBo;
import com.sqx.app.consulting.prescription.domain.bo.PrescriptionAdminPageBo;
import com.sqx.app.consulting.prescription.domain.vo.PrescriptionAdminVo;
import com.sqx.app.consulting.prescription.service.PrescriptionAdminService;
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
 * 管理端-处方追溯
 */
@Tag(name = "管理端-处方追溯", description = "管理端-处方追溯")
@RestController
@RequestMapping("/admin/prescription")
public class AdminPrescriptionController {

    @Resource
    private PrescriptionAdminService prescriptionAdminService;

    @Operation(summary = "处方分页")
    @PostMapping("page")
    public Result<IPage<PrescriptionAdminVo>> page(@RequestBody @Validated PrescriptionAdminPageBo bo) {
        return Result.success(prescriptionAdminService.page(bo));
    }

    @Operation(summary = "处方详情")
    @PostMapping("info")
    public Result<PrescriptionAdminVo> info(@RequestBody @Validated PrescriptionAdminInfoBo bo) {
        return Result.success(prescriptionAdminService.info(bo));
    }
}
