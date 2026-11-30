package com.sqx.app.consulting.trouble.controller;

import com.sqx.app.consulting.trouble.domain.vo.TroubleGroupVo;
import com.sqx.app.consulting.trouble.domain.vo.TroubleListVo;
import com.sqx.app.consulting.trouble.service.TroubleCatalogService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 法律分类（用户端）
 */
@Tag(name = "用户端-法律分类", description = "首页筛选法律分类")
@RestController
@RequestMapping("/app/trouble")
public class AppTroubleController {

    @Resource
    private TroubleCatalogService troubleCatalogService;

    @Operation(summary = "一级法律分类列表（首页金刚区）")
    @GetMapping("list")
    public Result<List<TroubleListVo>> list() {
        return Result.success(troubleCatalogService.listAll());
    }

    @Operation(summary = "一级法律分类列表（POST 兼容）")
    @PostMapping("list")
    public Result<List<TroubleListVo>> listPost() {
        return Result.success(troubleCatalogService.listAll());
    }

    @Operation(summary = "分组法律分类列表（筛选面板）")
    @GetMapping("groupList")
    public Result<List<TroubleGroupVo>> groupList() {
        return Result.success(troubleCatalogService.listGrouped());
    }

    @Operation(summary = "分组法律分类列表（POST 兼容）")
    @PostMapping("groupList")
    public Result<List<TroubleGroupVo>> groupListPost() {
        return Result.success(troubleCatalogService.listGrouped());
    }
}
