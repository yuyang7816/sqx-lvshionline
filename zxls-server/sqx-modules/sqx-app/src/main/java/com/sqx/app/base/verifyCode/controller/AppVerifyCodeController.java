package com.sqx.app.base.verifyCode.controller;

import com.sqx.app.base.constants.BaseConstant;
import com.sqx.app.base.verifyCode.domain.bo.SendEmailCodeBO;
import com.sqx.app.base.verifyCode.domain.bo.SendPhoneCodeBO;
import com.sqx.app.base.verifyCode.service.VerifyCodeService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户端-验证码
 */
@Tag(name = "用户端-验证码", description = "用户端-验证码")
@RestController
@RequestMapping(BaseConstant.BASE_APP_PREFIX + "/verifyCode")
public class AppVerifyCodeController {

    @Autowired
    private VerifyCodeService verifyCodeService;

    @Operation(summary = "发送手机验证码")
    @PostMapping("sendPhoneCode")
    public Result<Void> sendPhoneCode(@RequestBody @Validated SendPhoneCodeBO sendPhoneCodeBO) {
        verifyCodeService.sendPhoneCode(sendPhoneCodeBO.getPhone(), sendPhoneCodeBO.getBizCode());
        return Result.success();
    }

    @Operation(summary = "发送邮箱验证码")
    @PostMapping("sendMailCode")
    public Result<Void> sendMailCode(@RequestBody @Validated SendEmailCodeBO sendEmailCodeBO) {
        verifyCodeService.sendMailCode(sendEmailCodeBO.getEmail(), sendEmailCodeBO.getBizCode());
        return Result.success();
    }
}
