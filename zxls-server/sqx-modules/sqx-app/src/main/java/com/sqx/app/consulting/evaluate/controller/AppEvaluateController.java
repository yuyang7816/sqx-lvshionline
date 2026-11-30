package com.sqx.app.consulting.evaluate.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.consulting.evaluate.domain.bo.AddEvaluateBo;
import com.sqx.app.consulting.evaluate.service.EvaluateBizService;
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
 * 用户端-提交评价（§4.5.2）
 */
@Tag(name = "用户端-评价", description = "提交评价")
@RestController
@RequestMapping("/app/evaluate")
public class AppEvaluateController {

    @Resource
    private EvaluateBizService evaluateBizService;

    @Operation(summary = "提交评价")
    @Login
    @PostMapping("addEvaluate")
    public Result<Void> addEvaluate(@RequestBody AddEvaluateBo bo,
                                    @RequestAttribute("userId") Long userId) {
        evaluateBizService.addEvaluate(bo, userId);
        return Result.success();
    }
}
