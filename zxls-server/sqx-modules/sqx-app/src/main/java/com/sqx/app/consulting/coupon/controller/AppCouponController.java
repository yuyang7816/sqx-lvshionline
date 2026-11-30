package com.sqx.app.consulting.coupon.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.consulting.coupon.domain.bo.CouponAvailableBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponMyPageBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponReceiveBo;
import com.sqx.app.consulting.coupon.domain.vo.CouponAvailableVo;
import com.sqx.app.consulting.coupon.domain.vo.CouponClaimableVo;
import com.sqx.app.consulting.coupon.domain.vo.CouponMyPageVo;
import com.sqx.app.consulting.coupon.domain.vo.CouponReceiveVo;
import com.sqx.app.consulting.coupon.service.CouponBizService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 用户端-优惠券（§4.7）
 */
@Tag(name = "用户端-优惠券", description = "我的券/可用券/领取")
@RestController
@RequestMapping("/app/coupon")
public class AppCouponController {

    @Resource
    private CouponBizService couponBizService;

    @Operation(summary = "我的优惠券分页")
    @Login
    @PostMapping("myPage")
    public Result<IPage<CouponMyPageVo>> myPage(@RequestBody CouponMyPageBo bo,
                                                 @RequestAttribute("userId") Long userId) {
        return Result.success(couponBizService.myPage(bo, userId));
    }

    @Operation(summary = "下单可用券")
    @Login
    @PostMapping("available")
    public Result<CouponAvailableVo> available(@RequestBody CouponAvailableBo bo,
                                                @RequestAttribute("userId") Long userId) {
        return Result.success(couponBizService.available(bo, userId));
    }

    @Operation(summary = "领券中心-可领模板列表")
    @Login
    @PostMapping("claimable")
    public Result<List<CouponClaimableVo>> claimable(@RequestAttribute("userId") Long userId) {
        return Result.success(couponBizService.claimable(userId));
    }

    @Operation(summary = "领取优惠券")
    @Login
    @PostMapping("receive")
    public Result<CouponReceiveVo> receive(@RequestBody CouponReceiveBo bo,
                                            @RequestAttribute("userId") Long userId) {
        return Result.success(couponBizService.receive(bo, userId));
    }
}
