package com.sqx.app.consulting.evaluate.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.evaluate.domain.bo.PagePractitionerCommentBo;
import com.sqx.app.consulting.evaluate.domain.vo.EvaluateCommentVo;
import com.sqx.app.consulting.evaluate.service.EvaluateBizService;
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
 * 用户端-评价列表（§4.5.1）
 */
@Tag(name = "用户端-评价", description = "律师评价列表")
@RestController
@RequestMapping("/app/user/comment")
public class AppUserCommentController {

    @Resource
    private EvaluateBizService evaluateBizService;

    @Operation(summary = "律师评价分页（用户看）")
    @PostMapping("pagePractitioner")
    public Result<IPage<EvaluateCommentVo>> pagePractitioner(@RequestBody @Validated PagePractitionerCommentBo bo) {
        return Result.success(evaluateBizService.pagePractitionerComment(bo));
    }
}
