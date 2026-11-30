package com.sqx.app.base.user.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.base.user.service.UserService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 用户端用户扩展接口（/app/user 前缀）
 */
@Tag(name = "用户端-用户扩展", description = "用户端-用户扩展")
@RestController
@RequestMapping("/app/user")
public class AppUserProfileController {

    @Resource
    private UserService userService;

    @Operation(summary = "更新用户头像 URL")
    @Login
    @PostMapping("updateUserImageUrl")
    public Result<Void> updateUserImageUrl(@RequestAttribute("userId") Long userId,
                                           @RequestParam(value = "avatar", required = false) String avatarParam,
                                           @RequestBody(required = false) Map<String, String> body) {
        String avatar = avatarParam;
        if (avatar == null && body != null) {
            avatar = body.get("avatar");
        }
        userService.updateAvatar(userId, avatar);
        return Result.success();
    }
}
