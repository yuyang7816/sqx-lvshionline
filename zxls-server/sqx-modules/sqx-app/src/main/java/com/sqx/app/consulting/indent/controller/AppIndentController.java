package com.sqx.app.consulting.indent.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.consulting.indent.domain.bo.IndentCancelBo;
import com.sqx.app.consulting.indent.domain.bo.IndentCreateBo;
import com.sqx.app.consulting.indent.domain.bo.IndentInfoBo;
import com.sqx.app.consulting.indent.domain.bo.IndentMyConsultingPageBo;
import com.sqx.app.consulting.indent.domain.bo.IndentOrderActionBo;
import com.sqx.app.consulting.indent.domain.bo.IndentPayBo;
import com.sqx.app.consulting.indent.domain.bo.IndentPreviewBo;
import com.sqx.app.consulting.indent.domain.bo.IndentPractitionerPageBo;
import com.sqx.app.consulting.indent.domain.bo.IndentRefundApplyBo;
import com.sqx.app.consulting.indent.domain.bo.IndentUserPageBo;
import com.sqx.app.consulting.indent.domain.vo.IndentCardVo;
import com.sqx.app.consulting.indent.domain.vo.IndentCreateVo;
import com.sqx.app.consulting.indent.domain.vo.IndentInfoVo;
import com.sqx.app.consulting.indent.domain.vo.IndentPayResultVo;
import com.sqx.app.consulting.indent.domain.vo.IndentPractitionerCardVo;
import com.sqx.app.consulting.indent.domain.vo.IndentPreviewVo;
import com.sqx.app.consulting.indent.domain.vo.IndentStartVo;
import com.sqx.app.consulting.indent.service.IndentBizService;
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
 * 用户端-订单/支付（§4.9）
 */
@Tag(name = "用户端-订单", description = "计价/建单/支付/查单/运营")
@RestController
@RequestMapping("/app/indent")
public class AppIndentController {

    @Resource
    private IndentBizService indentBizService;

    @Operation(summary = "下单预览计价")
    @Login
    @PostMapping("preview")
    public Result<IndentPreviewVo> preview(@RequestBody IndentPreviewBo bo,
                                           @RequestAttribute("userId") Long userId) {
        return Result.success(indentBizService.preview(bo, userId));
    }

    @Operation(summary = "创建订单")
    @Login
    @PostMapping("create")
    public Result<IndentCreateVo> create(@RequestBody IndentCreateBo bo,
                                          @RequestAttribute("userId") Long userId) {
        return Result.success(indentBizService.create(bo, userId));
    }

    @Operation(summary = "拉起支付")
    @Login
    @PostMapping("pay")
    public Result<String> pay(@RequestBody IndentPayBo bo,
                               @RequestAttribute("userId") Long userId) {
        return Result.success(indentBizService.pay(bo, userId));
    }

    @Operation(summary = "支付结果查询")
    @Login
    @GetMapping("payResult")
    public Result<IndentPayResultVo> payResult(@RequestParam("orderId") Long orderId,
                                                @RequestAttribute("userId") Long userId) {
        return Result.success(indentBizService.payResult(orderId, userId));
    }

    @Operation(summary = "用户订单分页")
    @Login
    @PostMapping("userPage")
    public Result<IPage<IndentCardVo>> userPage(@RequestBody IndentUserPageBo bo,
                                                 @RequestAttribute("userId") Long userId) {
        return Result.success(indentBizService.userPage(bo, userId));
    }

    @Operation(summary = "订单详情（主路径）")
    @Login
    @GetMapping("getIndentInfo")
    public Result<IndentInfoVo> getIndentInfo(@RequestParam(value = "indentId", required = false) Long indentId,
                                               @RequestParam(value = "orderId", required = false) Long orderId,
                                               @RequestAttribute("userId") Long userId) {
        return Result.success(indentBizService.getIndentInfo(orderId, indentId, userId));
    }

    @Operation(summary = "订单详情（别名）")
    @Login
    @PostMapping("info")
    public Result<IndentInfoVo> info(@RequestBody IndentInfoBo bo,
                                      @RequestAttribute("userId") Long userId) {
        return Result.success(indentBizService.getIndentInfo(bo.getOrderId(), bo.getIndentId(), userId));
    }

    @Operation(summary = "取消订单")
    @Login
    @PostMapping("cancel")
    public Result<Void> cancel(@RequestBody IndentCancelBo bo,
                                @RequestAttribute("userId") Long userId) {
        indentBizService.cancel(bo, userId);
        return Result.success();
    }

    @Operation(summary = "申请退款")
    @Login
    @PostMapping("refundApply")
    public Result<Void> refundApply(@RequestBody IndentRefundApplyBo bo,
                                     @RequestAttribute("userId") Long userId) {
        indentBizService.refundApply(bo, userId);
        return Result.success();
    }

    @Operation(summary = "我的咨询分页")
    @Login
    @PostMapping("myConsultingPage")
    public Result<IPage<IndentCardVo>> myConsultingPage(@RequestBody IndentMyConsultingPageBo bo,
                                                          @RequestAttribute("userId") Long userId) {
        return Result.success(indentBizService.myConsultingPage(bo, userId));
    }

    @Operation(summary = "律师累计咨询分页")
    @Login
    @PostMapping("practitionerPage")
    public Result<IPage<IndentPractitionerCardVo>> practitionerPage(@RequestBody IndentPractitionerPageBo bo,
                                                                      @RequestAttribute("userId") Long userId) {
        return Result.success(indentBizService.practitionerPage(bo, userId));
    }

    @Operation(summary = "开始咨询")
    @Login
    @PostMapping("start")
    public Result<IndentStartVo> start(@RequestBody IndentOrderActionBo bo,
                                        @RequestAttribute("userId") Long userId) {
        return Result.success(indentBizService.start(bo, userId));
    }

    @Operation(summary = "结束服务")
    @Login
    @PostMapping("finishIndent")
    public Result<Void> finishIndent(@RequestBody IndentOrderActionBo bo,
                                      @RequestAttribute("userId") Long userId) {
        indentBizService.finishIndent(bo, userId);
        return Result.success();
    }
}
