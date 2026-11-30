package com.sqx.app.vip.order.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.vip.common.enums.VipTargetRole;
import com.sqx.app.vip.order.domain.bo.VipOrderCreateAndPayBo;
import com.sqx.app.vip.order.domain.vo.VipMyInfoVo;
import com.sqx.app.vip.order.domain.vo.VipOrderCreateAndPayVo;
import com.sqx.app.vip.order.domain.vo.VipOrderPayResultVo;
import com.sqx.app.vip.order.service.VipBizService;
import com.sqx.app.vip.plan.domain.vo.VipPlanVo;
import com.sqx.app.vip.plan.service.VipPlanService;
import com.sqx.app.vip.rights.domain.vo.VipRightsVo;
import com.sqx.app.vip.rights.service.VipRightsService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 律师端-会员购买 / 我的会员
 */
@Tag(name = "律师端-会员", description = "律师会员套餐/权益/购买/我的会员")
@RestController
@RequestMapping("/app/practitioner/vip")
public class AppPractitionerVipController {

    @Resource
    private VipBizService vipBizService;
    @Resource
    private VipPlanService vipPlanService;
    @Resource
    private VipRightsService vipRightsService;

    @Operation(summary = "律师会员套餐列表")
    @PostMapping("/plan/list")
    public Result<List<VipPlanVo>> planList() {
        return Result.success(vipPlanService.listByTargetRole(VipTargetRole.PRACTITIONER.getCode()));
    }

    @Operation(summary = "律师会员权益列表")
    @PostMapping("/rights/list")
    public Result<List<VipRightsVo>> rightsList() {
        return Result.success(vipRightsService.listByTargetRole(VipTargetRole.PRACTITIONER.getCode()));
    }

    @Operation(summary = "创建律师会员订单并支付")
    @Login
    @PostMapping("/order/createAndPay")
    public Result<VipOrderCreateAndPayVo> createAndPay(@RequestBody VipOrderCreateAndPayBo bo,
                                                       @RequestAttribute("userId") Long userId) {
        return Result.success(vipBizService.createAndPay(bo, userId, VipTargetRole.PRACTITIONER));
    }

    @Operation(summary = "查询律师会员订单支付结果")
    @Login
    @GetMapping("/order/payResult")
    public Result<VipOrderPayResultVo> payResult(@RequestParam("orderId") Long orderId,
                                                 @RequestAttribute("userId") Long userId) {
        return Result.success(vipBizService.payResult(orderId, userId));
    }

    @Operation(summary = "我的律师会员信息")
    @Login
    @GetMapping("/myInfo")
    public Result<VipMyInfoVo> myInfo(@RequestAttribute("userId") Long userId) {
        return Result.success(vipBizService.myInfo(userId, VipTargetRole.PRACTITIONER));
    }
}
