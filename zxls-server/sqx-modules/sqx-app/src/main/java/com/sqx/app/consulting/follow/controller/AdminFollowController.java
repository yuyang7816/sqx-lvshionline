package com.sqx.app.consulting.follow.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.follow.domain.bo.FollowAdminPageBo;
import com.sqx.app.consulting.follow.domain.vo.FollowAdminVo;
import com.sqx.app.consulting.follow.service.FollowAdminService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Tag(name = "管理端-关注粉丝", description = "用户关注律师关系查询")
@RestController
@RequestMapping("/admin/follow")
public class AdminFollowController {

    @Resource
    private FollowAdminService followAdminService;

    @Operation(summary = "关注关系分页")
    @PostMapping("page")
    public Result<IPage<FollowAdminVo>> page(@RequestBody @Validated FollowAdminPageBo bo) {
        return Result.success(followAdminService.page(bo));
    }
}
