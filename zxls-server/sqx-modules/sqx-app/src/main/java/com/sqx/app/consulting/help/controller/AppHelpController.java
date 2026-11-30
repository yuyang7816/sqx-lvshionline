package com.sqx.app.consulting.help.controller;

import com.sqx.app.consulting.help.domain.vo.HelpArticleInfoVo;
import com.sqx.app.consulting.help.domain.vo.HelpCategoryListVo;
import com.sqx.app.consulting.help.service.HelpBizService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 用户端-帮助中心（§4.15.7/4.15.8）
 */
@Tag(name = "用户端-帮助中心", description = "帮助分类与文章详情")
@RestController
@RequestMapping("/app/help")
public class AppHelpController {

    @Resource
    private HelpBizService helpBizService;

    @Operation(summary = "帮助分类列表")
    @GetMapping("category/list")
    public Result<List<HelpCategoryListVo>> categoryList() {
        return Result.success(helpBizService.categoryList());
    }

    @Operation(summary = "帮助文章详情")
    @GetMapping("article/info")
    public Result<HelpArticleInfoVo> articleInfo(@RequestParam(value = "helpWordId", required = false) Long helpWordId,
                                                    @RequestParam(value = "id", required = false) Long id) {
        return Result.success(helpBizService.articleInfo(helpWordId, id));
    }
}
