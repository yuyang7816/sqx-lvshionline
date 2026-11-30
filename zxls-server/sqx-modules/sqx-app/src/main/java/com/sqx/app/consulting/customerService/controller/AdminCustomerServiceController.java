package com.sqx.app.consulting.customerService.controller;

import com.sqx.app.consulting.customerService.domain.bo.CustomerServiceConfigUpdateBo;
import com.sqx.app.consulting.customerService.domain.vo.CustomerServiceConfigAdminVo;
import com.sqx.app.consulting.customerService.service.CustomerServiceAdminService;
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
 * 管理端-客服配置（§6）
 */
@Tag(name = "管理端-客服配置", description = "客服电话/企微/二维码配置")
@RestController
@RequestMapping("/admin/customerService")
public class AdminCustomerServiceController {

    @Resource
    private CustomerServiceAdminService customerServiceAdminService;

    @Operation(summary = "获取客服配置")
    @PostMapping("config")
    public Result<CustomerServiceConfigAdminVo> config() {
        return Result.success(customerServiceAdminService.getConfig());
    }

    @Operation(summary = "更新客服配置")
    @PostMapping("config/update")
    public Result<Void> updateConfig(@RequestBody @Validated CustomerServiceConfigUpdateBo bo) {
        customerServiceAdminService.updateConfig(bo);
        return Result.success();
    }
}
