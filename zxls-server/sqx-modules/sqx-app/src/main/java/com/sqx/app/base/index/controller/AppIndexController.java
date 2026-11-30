package com.sqx.app.base.index.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.base.index.domain.vo.MyDataVo;
import com.sqx.app.base.index.service.MyDataService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 首页/我的页
 */
@Tag(name = "用户端-首页", description = "用户端-首页")
@RestController
@RequestMapping("/app/index")
public class AppIndexController {

    @Resource
    private MyDataService myDataService;

    @Operation(summary = "我的页统计")
    @Login
    @GetMapping("myData")
    public Result<MyDataVo> myData(@RequestAttribute("userId") Long userId) {
        return Result.success(myDataService.getMyData(userId));
    }
}
