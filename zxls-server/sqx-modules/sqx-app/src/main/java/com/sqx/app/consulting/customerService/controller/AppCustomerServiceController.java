package com.sqx.app.consulting.customerService.controller;

import com.sqx.app.consulting.customerService.domain.vo.CustomerServiceConfigVo;
import com.sqx.app.consulting.customerService.service.CustomerServiceBizService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 用户端-客服配置（§4.15.4）
 */
@Tag(name = "用户端-客服配置", description = "客服中心配置")
@RestController
@RequestMapping("/app/customerService")
public class AppCustomerServiceController {

    @Resource
    private CustomerServiceBizService customerServiceBizService;

    @Operation(summary = "客服配置")
    @GetMapping("config")
    public Result<CustomerServiceConfigVo> config() {
        return Result.success(customerServiceBizService.getConfig());
    }
}
