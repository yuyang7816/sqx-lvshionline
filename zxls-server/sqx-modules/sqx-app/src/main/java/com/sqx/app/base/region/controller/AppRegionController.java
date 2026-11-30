package com.sqx.app.base.region.controller;

import com.sqx.app.base.region.domain.vo.CityVo;
import com.sqx.app.base.region.service.RegionService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 地区/城市
 */
@Tag(name = "用户端-地区", description = "用户端-地区")
@RestController
@RequestMapping("/app/region")
public class AppRegionController {

    @Resource
    private RegionService regionService;

    @Operation(summary = "城市列表")
    @GetMapping("cityList")
    public Result<List<CityVo>> cityList() {
        return Result.success(regionService.listCities());
    }
}
