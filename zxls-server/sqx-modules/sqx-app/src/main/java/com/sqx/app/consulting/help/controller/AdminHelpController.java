package com.sqx.app.consulting.help.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.help.domain.bo.HelpArticleInfoBo;
import com.sqx.app.consulting.help.domain.bo.HelpArticlePageBo;
import com.sqx.app.consulting.help.domain.bo.HelpArticleSaveBo;
import com.sqx.app.consulting.help.domain.bo.HelpArticleUpdateBo;
import com.sqx.app.consulting.help.domain.bo.HelpCategoryInfoBo;
import com.sqx.app.consulting.help.domain.bo.HelpCategoryPageBo;
import com.sqx.app.consulting.help.domain.bo.HelpCategorySaveBo;
import com.sqx.app.consulting.help.domain.bo.HelpCategoryUpdateBo;
import com.sqx.app.consulting.help.domain.vo.HelpArticleVo;
import com.sqx.app.consulting.help.domain.vo.HelpCategoryVo;
import com.sqx.app.consulting.help.service.HelpAdminService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 管理端-帮助中心 CRUD（§6）
 */
@Tag(name = "管理端-帮助中心", description = "帮助分类与文章 CRUD")
@RestController
@RequestMapping("/admin/help")
public class AdminHelpController {

    @Resource
    private HelpAdminService helpAdminService;

    @Operation(summary = "帮助分类分页")
    @PostMapping("category/page")
    public Result<IPage<HelpCategoryVo>> categoryPage(@RequestBody @Validated HelpCategoryPageBo bo) {
        return Result.success(helpAdminService.categoryPage(bo));
    }

    @Operation(summary = "帮助分类全量列表（下拉）")
    @PostMapping("category/list")
    public Result<List<HelpCategoryVo>> categoryList() {
        return Result.success(helpAdminService.categoryListAll());
    }

    @Operation(summary = "帮助分类详情")
    @PostMapping("category/info")
    public Result<HelpCategoryVo> categoryInfo(@RequestBody @Validated HelpCategoryInfoBo bo) {
        return Result.success(helpAdminService.categoryInfo(bo));
    }

    @Operation(summary = "新增帮助分类")
    @PostMapping("category/save")
    public Result<Void> categorySave(@RequestBody @Validated HelpCategorySaveBo bo) {
        helpAdminService.categorySave(bo);
        return Result.success();
    }

    @Operation(summary = "更新帮助分类")
    @PostMapping("category/update")
    public Result<Void> categoryUpdate(@RequestBody @Validated HelpCategoryUpdateBo bo) {
        helpAdminService.categoryUpdate(bo);
        return Result.success();
    }

    @Operation(summary = "删除帮助分类")
    @PostMapping("category/delete")
    public Result<Void> categoryDelete(@RequestBody @Validated HelpCategoryInfoBo bo) {
        helpAdminService.categoryDelete(bo);
        return Result.success();
    }

    @Operation(summary = "帮助文章分页")
    @PostMapping("article/page")
    public Result<IPage<HelpArticleVo>> articlePage(@RequestBody @Validated HelpArticlePageBo bo) {
        return Result.success(helpAdminService.articlePage(bo));
    }

    @Operation(summary = "帮助文章详情")
    @PostMapping("article/info")
    public Result<HelpArticleVo> articleInfo(@RequestBody @Validated HelpArticleInfoBo bo) {
        return Result.success(helpAdminService.articleInfo(bo));
    }

    @Operation(summary = "新增帮助文章")
    @PostMapping("article/save")
    public Result<Void> articleSave(@RequestBody @Validated HelpArticleSaveBo bo) {
        helpAdminService.articleSave(bo);
        return Result.success();
    }

    @Operation(summary = "更新帮助文章")
    @PostMapping("article/update")
    public Result<Void> articleUpdate(@RequestBody @Validated HelpArticleUpdateBo bo) {
        helpAdminService.articleUpdate(bo);
        return Result.success();
    }

    @Operation(summary = "删除帮助文章")
    @PostMapping("article/delete")
    public Result<Void> articleDelete(@RequestBody @Validated HelpArticleInfoBo bo) {
        helpAdminService.articleDelete(bo);
        return Result.success();
    }
}
