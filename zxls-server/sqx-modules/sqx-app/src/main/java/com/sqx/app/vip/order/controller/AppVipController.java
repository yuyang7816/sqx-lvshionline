package com.sqx.app.vip.order.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.vip.order.domain.bo.VipOrderCreateAndPayBo;
import com.sqx.app.vip.order.domain.vo.VipMyInfoVo;
import com.sqx.app.vip.order.domain.vo.VipOrderCreateAndPayVo;
import com.sqx.app.vip.order.domain.vo.VipOrderPayResultVo;
import com.sqx.app.vip.order.service.VipBizService;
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

/**
 * 用户端-会员购买/我的会员（§4.13.3～§4.13.4）
 */
@Tag(name = "用户端-会员", description = "会员购买开通/我的会员")
@RestController
@RequestMapping("/app/vip")
public class AppVipController {

    @Resource
    private VipBizService vipBizService;

    @Operation(summary = "创建会员订单并支付")
    @Login
    @PostMapping("order/createAndPay")
    public Result<VipOrderCreateAndPayVo> createAndPay(@RequestBody VipOrderCreateAndPayBo bo,
                                                        @RequestAttribute("userId") Long userId) {
        return Result.success(vipBizService.createAndPay(bo, userId));
    }

    @Operation(summary = "查询会员订单支付结果")
    @Login
    @GetMapping("order/payResult")
    public Result<VipOrderPayResultVo> payResult(@RequestParam("orderId") Long orderId,
                                                 @RequestAttribute("userId") Long userId) {
        return Result.success(vipBizService.payResult(orderId, userId));
    }

    @Operation(summary = "我的会员信息")
    @Login
    @GetMapping("myInfo")
    public Result<VipMyInfoVo> myInfo(@RequestAttribute("userId") Long userId) {
        return Result.success(vipBizService.myInfo(userId));
    }
}
