package com.sqx.app.consulting.notice.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.consulting.notice.domain.bo.NoticePageBo;
import com.sqx.app.consulting.notice.domain.bo.NoticeReadBo;
import com.sqx.app.consulting.notice.domain.vo.NoticeVo;
import com.sqx.app.consulting.notice.service.NoticeBizService;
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
 * 用户端-系统通知（§4.15.10/4.15.11）
 */
@Tag(name = "用户端-系统通知", description = "系统通知分页与已读")
@RestController
@RequestMapping("/app/notice")
public class AppNoticeController {

    @Resource
    private NoticeBizService noticeBizService;

    @Login
    @Operation(summary = "系统通知分页")
    @PostMapping("page")
    public Result<IPage<NoticeVo>> page(@RequestAttribute("userId") Long userId,
                                          @RequestBody NoticePageBo bo) {
        return Result.success(noticeBizService.page(bo, userId));
    }

    @Login
    @Operation(summary = "通知已读")
    @PostMapping("read")
    public Result<Void> read(@RequestAttribute("userId") Long userId,
                               @RequestBody NoticeReadBo bo) {
        noticeBizService.read(bo, userId);
        return Result.success();
    }
}
