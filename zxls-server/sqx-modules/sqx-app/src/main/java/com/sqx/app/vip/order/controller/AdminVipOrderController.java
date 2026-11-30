package com.sqx.app.vip.order.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.vip.order.domain.bo.VipOrderAdminPageBo;
import com.sqx.app.vip.order.domain.vo.VipOrderAdminVo;
import com.sqx.app.vip.order.service.VipOrderAdminService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Tag(name = "管理端-VIP订单", description = "VIP订单与在期会员查询")
@RestController
@RequestMapping("/admin/vip/order")
public class AdminVipOrderController {

    @Resource
    private VipOrderAdminService vipOrderAdminService;

    @Operation(summary = "VIP订单分页")
    @PostMapping("page")
    public Result<IPage<VipOrderAdminVo>> page(@RequestBody @Validated VipOrderAdminPageBo bo) {
        return Result.success(vipOrderAdminService.page(bo));
    }
}
