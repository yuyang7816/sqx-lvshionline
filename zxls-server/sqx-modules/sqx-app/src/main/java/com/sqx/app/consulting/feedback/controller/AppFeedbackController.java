package com.sqx.app.consulting.feedback.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.consulting.feedback.domain.bo.FeedbackSaveBo;
import com.sqx.app.consulting.feedback.service.FeedbackBizService;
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
 * 用户端-意见反馈（§4.15.9）
 */
@Tag(name = "用户端-意见反馈", description = "提交意见反馈")
@RestController
@RequestMapping("/app/feedback")
public class AppFeedbackController {

    @Resource
    private FeedbackBizService feedbackBizService;

    @Login
    @Operation(summary = "提交意见反馈")
    @PostMapping("save")
    public Result<Void> save(@RequestAttribute("userId") Long userId,
                               @RequestBody FeedbackSaveBo bo) {
        feedbackBizService.save(bo, userId);
        return Result.success();
    }
}
