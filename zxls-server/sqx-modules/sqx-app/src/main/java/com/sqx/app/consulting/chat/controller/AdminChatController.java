package com.sqx.app.consulting.chat.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.chat.domain.bo.ChatAdminMessagePageBo;
import com.sqx.app.consulting.chat.domain.bo.ChatAdminSessionInfoBo;
import com.sqx.app.consulting.chat.domain.bo.ChatAdminSessionPageBo;
import com.sqx.app.consulting.chat.domain.vo.ChatAdminMessageVo;
import com.sqx.app.consulting.chat.domain.vo.ChatAdminSessionInfoVo;
import com.sqx.app.consulting.chat.domain.vo.ChatAdminSessionVo;
import com.sqx.app.consulting.chat.service.ChatAdminService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 管理端-会话监管
 */
@Tag(name = "管理端-会话监管", description = "管理端-会话监管")
@RestController
@RequestMapping("/admin/chat")
public class AdminChatController {

    @Resource
    private ChatAdminService chatAdminService;

    @Operation(summary = "会话分页")
    @PostMapping("sessionPage")
    public Result<IPage<ChatAdminSessionVo>> sessionPage(@RequestBody @Validated ChatAdminSessionPageBo bo) {
        return Result.success(chatAdminService.sessionPage(bo));
    }

    @Operation(summary = "会话详情")
    @PostMapping("sessionInfo")
    public Result<ChatAdminSessionInfoVo> sessionInfo(@RequestBody @Validated ChatAdminSessionInfoBo bo) {
        return Result.success(chatAdminService.sessionInfo(bo));
    }

    @Operation(summary = "消息分页")
    @PostMapping("messagePage")
    public Result<IPage<ChatAdminMessageVo>> messagePage(@RequestBody @Validated ChatAdminMessagePageBo bo) {
        return Result.success(chatAdminService.messagePage(bo));
    }
}
