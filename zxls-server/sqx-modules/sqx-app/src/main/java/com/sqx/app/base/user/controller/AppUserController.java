package com.sqx.app.base.user.controller;

import com.sqx.app.base.constants.BaseConstant;
import com.sqx.app.base.message.domain.bo.LogOffBo;
import com.sqx.app.base.user.domain.bo.ForgetPasswordBO;
import com.sqx.app.base.user.domain.bo.UpdateUserBO;
import com.sqx.app.base.user.domain.vo.UserVo;
import com.sqx.app.base.user.service.UserService;
import com.sqx.common.core.domain.Result;
import com.sqx.app.base.auth.auth.annotation.Login;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户端-用户
 */
@Tag(name = "用户端-用户", description = "用户端-用户")
@RestController
@RequestMapping(BaseConstant.BASE_APP_PREFIX + "/user")
public class AppUserController {

    @Autowired
    private UserService userService;

    @Operation(summary = "获取当前登录用户信息")
    @Login
    @GetMapping("info")
    public Result<UserVo> info(@RequestAttribute("userId") Long userId) {
        return userService.info(userId);
    }

    @Operation(summary = "根据id获取用户信息")
    @Login
    @GetMapping("getUserInfoById")
    public Result<UserVo> getUserInfoById(Long userId) {
        return userService.info(userId);
    }

    @Operation(summary = "忘记密码")
    @Login
    @PostMapping("forgetPassword")
    public Result<Void> forgetPassword(@RequestAttribute("userId") Long userId, @RequestBody ForgetPasswordBO forgetPasswordBO) {
        forgetPasswordBO.setUserId(userId);
        return userService.forgetPassword(forgetPasswordBO);
    }

    @Operation(summary = "修改用户信息")
    @Login
    @PostMapping("update")
    public Result<Void> update(@RequestAttribute("userId") Long userId, @RequestBody UpdateUserBO updateUserBO) {
        userService.update(userId, updateUserBO);
        return Result.success();
    }

    @Operation(summary = "注销账号")
    @Login
    @PostMapping("logOff")
    public Result<Void> logOff(@RequestAttribute("userId") Long userId, @RequestBody(required = false) LogOffBo logOffBo) {
        String reason = logOffBo != null ? logOffBo.getReason() : null;
        userService.logOff(userId, reason);
        return Result.success();
    }
}
