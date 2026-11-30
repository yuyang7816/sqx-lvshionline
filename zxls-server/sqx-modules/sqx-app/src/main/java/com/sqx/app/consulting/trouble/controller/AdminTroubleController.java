package com.sqx.app.consulting.trouble.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.trouble.domain.bo.TroubleInfoBo;
import com.sqx.app.consulting.trouble.domain.bo.TroublePageBo;
import com.sqx.app.consulting.trouble.domain.bo.TroubleSaveBo;
import com.sqx.app.consulting.trouble.domain.bo.TroubleUpdateBo;
import com.sqx.app.consulting.trouble.domain.vo.TroubleVo;
import com.sqx.app.consulting.trouble.service.TroubleAdminService;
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
 * 管理端-法律分类 CRUD（§6）
 */
@Tag(name = "管理端-法律分类", description = "法律分类 CRUD")
@RestController
@RequestMapping("/admin/trouble")
public class AdminTroubleController {

    @Resource
    private TroubleAdminService troubleAdminService;

    @Operation(summary = "法律分类分页")
    @PostMapping("page")
    public Result<IPage<TroubleVo>> page(@RequestBody @Validated TroublePageBo bo) {
        return Result.success(troubleAdminService.page(bo));
    }

    @Operation(summary = "法律分类详情")
    @PostMapping("info")
    public Result<TroubleVo> info(@RequestBody @Validated TroubleInfoBo bo) {
        return Result.success(troubleAdminService.info(bo));
    }

    @Operation(summary = "新增法律分类")
    @PostMapping("save")
    public Result<Void> save(@RequestBody @Validated TroubleSaveBo bo) {
        troubleAdminService.save(bo);
        return Result.success();
    }

    @Operation(summary = "更新法律分类")
    @PostMapping("update")
    public Result<Void> update(@RequestBody @Validated TroubleUpdateBo bo) {
        troubleAdminService.update(bo);
        return Result.success();
    }

    @Operation(summary = "删除法律分类")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated TroubleInfoBo bo) {
        troubleAdminService.delete(bo);
        return Result.success();
    }
}
