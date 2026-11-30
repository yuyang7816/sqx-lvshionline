package com.sqx.app.consulting.coupon.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.coupon.domain.bo.CouponBatchGrantBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponGrantBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponTemplateInfoBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponTemplatePageBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponTemplateSaveBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponTemplateUpdateBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponUserAdminPageBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponUserVoidBo;
import com.sqx.app.consulting.coupon.domain.vo.CouponBatchGrantVo;
import com.sqx.app.consulting.coupon.domain.vo.CouponGrantVo;
import com.sqx.app.consulting.coupon.domain.vo.CouponTemplateVo;
import com.sqx.app.consulting.coupon.domain.vo.CouponUserAdminVo;
import com.sqx.app.consulting.coupon.service.CouponAdminService;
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
 * 管理端-优惠券模板与发放（§6）
 */
@Tag(name = "管理端-优惠券", description = "优惠券模板 CRUD 与向用户发放")
@RestController
@RequestMapping("/admin/coupon")
public class AdminCouponController {

    @Resource
    private CouponAdminService couponAdminService;

    @Operation(summary = "优惠券模板分页")
    @PostMapping("page")
    public Result<IPage<CouponTemplateVo>> page(@RequestBody @Validated CouponTemplatePageBo bo) {
        return Result.success(couponAdminService.page(bo));
    }

    @Operation(summary = "优惠券模板详情")
    @PostMapping("info")
    public Result<CouponTemplateVo> info(@RequestBody @Validated CouponTemplateInfoBo bo) {
        return Result.success(couponAdminService.info(bo));
    }

    @Operation(summary = "新增优惠券模板")
    @PostMapping("save")
    public Result<Void> save(@RequestBody @Validated CouponTemplateSaveBo bo) {
        couponAdminService.save(bo);
        return Result.success();
    }

    @Operation(summary = "更新优惠券模板")
    @PostMapping("update")
    public Result<Void> update(@RequestBody @Validated CouponTemplateUpdateBo bo) {
        couponAdminService.update(bo);
        return Result.success();
    }

    @Operation(summary = "删除优惠券模板")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated CouponTemplateInfoBo bo) {
        couponAdminService.delete(bo);
        return Result.success();
    }

    @Operation(summary = "向用户发放优惠券")
    @PostMapping("grant")
    public Result<CouponGrantVo> grant(@RequestBody @Validated CouponGrantBo bo) {
        return Result.success(couponAdminService.grant(bo));
    }

    @Operation(summary = "批量发放优惠券")
    @PostMapping("batchGrant")
    public Result<CouponBatchGrantVo> batchGrant(@RequestBody @Validated CouponBatchGrantBo bo) {
        return Result.success(couponAdminService.batchGrant(bo));
    }

    @Operation(summary = "用户优惠券台账分页")
    @PostMapping("userPage")
    public Result<IPage<CouponUserAdminVo>> userPage(@RequestBody @Validated CouponUserAdminPageBo bo) {
        return Result.success(couponAdminService.userCouponPage(bo));
    }

    @Operation(summary = "作废用户优惠券")
    @PostMapping("voidUserCoupon")
    public Result<Void> voidUserCoupon(@RequestBody @Validated CouponUserVoidBo bo) {
        couponAdminService.voidUserCoupon(bo);
        return Result.success();
    }
}
