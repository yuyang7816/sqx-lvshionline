package com.sqx.app.consulting.follow.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.consulting.follow.domain.bo.MyFollowListBo;
import com.sqx.app.consulting.follow.domain.bo.UserFollowSaveBo;
import com.sqx.app.consulting.follow.domain.vo.MyFollowListVo;
import com.sqx.app.consulting.follow.domain.vo.UserFollowToggleVo;
import com.sqx.app.consulting.follow.service.UserFollowBizService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 用户端-关注（§4.4.1 / §4.4.2）
 */
@Tag(name = "用户端-关注", description = "关注/取消关注、我的关注列表")
@RestController
@RequestMapping("/app/userFollow")
public class AppUserFollowController {

    @Resource
    private UserFollowBizService userFollowBizService;

    @Operation(summary = "关注或取消关注（详情页）")
    @Login
    @PostMapping("save")
    public Result<UserFollowToggleVo> save(@RequestBody UserFollowSaveBo bo,
                                           @RequestAttribute("userId") Long userId) {
        return Result.success(userFollowBizService.toggleFollow(bo, userId));
    }

    @Operation(summary = "我的关注列表")
    @Login
    @GetMapping("myFollowList")
    public Result<IPage<MyFollowListVo>> myFollowList(@Validated MyFollowListBo bo,
                                                      @RequestAttribute("userId") Long userId) {
        return Result.success(userFollowBizService.myFollowList(bo, userId));
    }
}
