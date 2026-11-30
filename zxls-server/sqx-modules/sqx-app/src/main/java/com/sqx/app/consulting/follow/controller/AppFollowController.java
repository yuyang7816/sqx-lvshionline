package com.sqx.app.consulting.follow.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.consulting.follow.domain.bo.FollowSaveFollowBo;
import com.sqx.app.consulting.follow.domain.vo.UserFollowToggleVo;
import com.sqx.app.consulting.follow.service.UserFollowBizService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 用户端-关注兼容 path（§4.4.1b 会话页 saveFollow）
 */
@Tag(name = "用户端-关注兼容", description = "会话页 follow/saveFollow")
@RestController
@RequestMapping("/app/follow")
public class AppFollowController {

    @Resource
    private UserFollowBizService userFollowBizService;

    @Operation(summary = "关注或取消关注（会话页 byUserId）")
    @Login
    @PostMapping("saveFollow")
    public Result<UserFollowToggleVo> saveFollow(@RequestBody FollowSaveFollowBo bo,
                                                 @RequestAttribute("userId") Long userId) {
        return Result.success(userFollowBizService.toggleFollowByUserId(bo, userId));
    }
}
