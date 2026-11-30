package com.sqx.app.consulting.feedback.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.feedback.domain.bo.FeedbackAdminHandleBo;
import com.sqx.app.consulting.feedback.domain.bo.FeedbackAdminInfoBo;
import com.sqx.app.consulting.feedback.domain.bo.FeedbackAdminPageBo;
import com.sqx.app.consulting.feedback.domain.vo.FeedbackAdminVo;
import com.sqx.app.consulting.feedback.service.FeedbackAdminService;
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
 * 管理端-意见反馈
 */
@Tag(name = "管理端-意见反馈", description = "管理端-意见反馈")
@RestController
@RequestMapping("/admin/feedback")
public class AdminFeedbackController {

    @Resource
    private FeedbackAdminService feedbackAdminService;

    @Operation(summary = "反馈分页")
    @PostMapping("page")
    public Result<IPage<FeedbackAdminVo>> page(@RequestBody @Validated FeedbackAdminPageBo bo) {
        return Result.success(feedbackAdminService.page(bo));
    }

    @Operation(summary = "反馈详情")
    @PostMapping("info")
    public Result<FeedbackAdminVo> info(@RequestBody @Validated FeedbackAdminInfoBo bo) {
        return Result.success(feedbackAdminService.info(bo));
    }

    @Operation(summary = "处理反馈")
    @PostMapping("handle")
    public Result<Void> handle(@RequestBody @Validated FeedbackAdminHandleBo bo) {
        feedbackAdminService.handle(bo);
        return Result.success();
    }
}
