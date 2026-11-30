package com.sqx.app.base.message.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.base.message.domain.bo.InsertMessageBo;
import com.sqx.app.base.message.service.AppMessageService;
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
 * 用户消息（含注销兼容 insertMessage）
 */
@Tag(name = "用户端-用户消息", description = "用户端-用户消息")
@RestController
@RequestMapping("/app/message")
public class AppMessageController {

    @Resource
    private AppMessageService appMessageService;

    @Operation(summary = "插入消息（state=4 为注销申请）")
    @Login
    @PostMapping("insertMessage")
    public Result<Void> insertMessage(@RequestAttribute("userId") Long userId,
                                      @RequestBody InsertMessageBo insertMessageBo) {
        appMessageService.insertMessage(userId, insertMessageBo);
        return Result.success();
    }
}
