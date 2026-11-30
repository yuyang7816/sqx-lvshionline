package com.sqx.app.vip.order.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.vip.order.domain.bo.VipExpireAdminPageBo;
import com.sqx.app.vip.order.domain.vo.VipExpireAdminVo;
import com.sqx.app.vip.order.service.VipExpireAdminService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Tag(name = "管理端-VIP到期监控", description = "临期/过期会员查询")
@RestController
@RequestMapping("/admin/vip/expire")
public class AdminVipExpireController {

    @Resource
    private VipExpireAdminService vipExpireAdminService;

    @Operation(summary = "VIP到期监控分页")
    @PostMapping("page")
    public Result<IPage<VipExpireAdminVo>> page(@RequestBody @Validated VipExpireAdminPageBo bo) {
        return Result.success(vipExpireAdminService.page(bo));
    }
}
