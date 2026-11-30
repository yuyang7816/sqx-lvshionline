package com.sqx.app.base.region.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.region.domain.bo.RegionCityInfoBo;
import com.sqx.app.base.region.domain.bo.RegionCityPageBo;
import com.sqx.app.base.region.domain.bo.RegionCitySaveBo;
import com.sqx.app.base.region.domain.bo.RegionCityUpdateBo;
import com.sqx.app.base.region.domain.vo.RegionCityAdminVo;
import com.sqx.app.base.region.service.RegionAdminService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Tag(name = "管理端-城市管理", description = "开城城市 CRUD")
@RestController
@RequestMapping("/admin/region/city")
public class AdminRegionCityController {

    @Resource
    private RegionAdminService regionAdminService;

    @Operation(summary = "城市分页")
    @PostMapping("page")
    public Result<IPage<RegionCityAdminVo>> page(@RequestBody @Validated RegionCityPageBo bo) {
        return Result.success(regionAdminService.page(bo));
    }

    @Operation(summary = "城市详情")
    @PostMapping("info")
    public Result<RegionCityAdminVo> info(@RequestBody @Validated RegionCityInfoBo bo) {
        return Result.success(regionAdminService.info(bo));
    }

    @Operation(summary = "新增城市")
    @PostMapping("save")
    public Result<Void> save(@RequestBody @Validated RegionCitySaveBo bo) {
        regionAdminService.save(bo);
        return Result.success();
    }

    @Operation(summary = "更新城市")
    @PostMapping("update")
    public Result<Void> update(@RequestBody @Validated RegionCityUpdateBo bo) {
        regionAdminService.update(bo);
        return Result.success();
    }

    @Operation(summary = "删除城市")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated RegionCityInfoBo bo) {
        regionAdminService.delete(bo);
        return Result.success();
    }
}
