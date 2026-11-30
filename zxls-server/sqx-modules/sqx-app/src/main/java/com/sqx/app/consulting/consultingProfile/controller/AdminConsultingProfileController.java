package com.sqx.app.consulting.consultingProfile.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.consultingProfile.domain.bo.ConsultingProfileAdminInfoBo;
import com.sqx.app.consulting.consultingProfile.domain.bo.ConsultingProfileAdminPageBo;
import com.sqx.app.consulting.consultingProfile.domain.vo.ConsultingProfileAdminVo;
import com.sqx.app.consulting.consultingProfile.service.ConsultingProfileAdminService;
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
 * 管理端-当事人档案
 */
@Tag(name = "管理端-当事人档案", description = "管理端-当事人档案")
@RestController
@RequestMapping("/admin/consultingProfile")
public class AdminConsultingProfileController {

    @Resource
    private ConsultingProfileAdminService consultingProfileAdminService;

    @Operation(summary = "档案分页")
    @PostMapping("page")
    public Result<IPage<ConsultingProfileAdminVo>> page(@RequestBody @Validated ConsultingProfileAdminPageBo bo) {
        return Result.success(consultingProfileAdminService.page(bo));
    }

    @Operation(summary = "档案详情")
    @PostMapping("info")
    public Result<ConsultingProfileAdminVo> info(@RequestBody @Validated ConsultingProfileAdminInfoBo bo) {
        return Result.success(consultingProfileAdminService.info(bo));
    }
}
