package com.sqx.app.base.verifyCode.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.verifyCode.domain.bo.VerifyCodeAdminPageBo;
import com.sqx.app.base.verifyCode.domain.vo.VerifyCodeAdminVo;
import com.sqx.app.base.verifyCode.service.AdminVerifyCodeService;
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
 * 管理端-验证码发送记录
 */
@Tag(name = "管理端-验证码", description = "短信验证码发送记录查询")
@RestController
@RequestMapping("/admin/verifyCode")
public class AdminVerifyCodeController {

    @Resource
    private AdminVerifyCodeService adminVerifyCodeService;

    @Operation(summary = "验证码发送记录分页")
    @PostMapping("page")
    public Result<IPage<VerifyCodeAdminVo>> page(@RequestBody @Validated VerifyCodeAdminPageBo bo) {
        return Result.success(adminVerifyCodeService.page(bo));
    }
}
