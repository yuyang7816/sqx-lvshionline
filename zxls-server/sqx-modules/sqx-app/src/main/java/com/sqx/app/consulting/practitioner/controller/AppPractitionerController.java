package com.sqx.app.consulting.practitioner.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.base.auth.auth.interceptor.AuthorizationInterceptor;
import com.sqx.app.consulting.evaluate.domain.bo.PractitionerCommentPageBo;
import com.sqx.app.consulting.evaluate.domain.vo.EvaluateCommentVo;
import com.sqx.app.consulting.evaluate.service.EvaluateBizService;
import com.sqx.app.consulting.follow.domain.bo.PractitionerFansPageBo;
import com.sqx.app.consulting.follow.domain.vo.PractitionerFanVo;
import com.sqx.app.consulting.follow.service.UserFollowBizService;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerApplyBo;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerInfoBo;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerListBo;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerOnlineStatusBo;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerPriceUpdateBo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerApplyVo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerInfoVo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerListVo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerMyApplyVo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerMyStatusVo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerTitleDictGroupVo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerWorkbenchSummaryVo;
import com.sqx.app.consulting.practitioner.service.PractitionerCatalogService;
import com.sqx.app.consulting.practitioner.service.PractitionerCoreService;
import com.sqx.app.wallet.income.domain.bo.PractitionerIncomePageBo;
import com.sqx.app.wallet.income.domain.vo.PractitionerIncomeVo;
import com.sqx.app.wallet.income.service.PractitionerIncomeService;
import com.sqx.common.core.domain.Result;
import com.sqx.common.shiro.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Objects;

/**
 * 律师（用户端）
 */
@Tag(name = "用户端-律师", description = "律师目录/详情/入驻/工作台")
@RestController
@RequestMapping("/app/practitioner")
public class AppPractitionerController {

    @Resource
    private PractitionerCatalogService practitionerCatalogService;
    @Resource
    private PractitionerCoreService practitionerCoreService;
    @Resource
    private UserFollowBizService userFollowBizService;
    @Resource
    private EvaluateBizService evaluateBizService;
    @Resource
    private PractitionerIncomeService practitionerIncomeService;
    @Resource
    private JwtUtil jwtUtil;

    @Operation(summary = "律师列表（按法律分类/关键词/排序）")
    @PostMapping("listByTroubleType")
    public Result<IPage<PractitionerListVo>> listByTroubleType(@RequestBody @Validated PractitionerListBo bo,
                                                               HttpServletRequest request) {
        Long userId = resolveOptionalUserId(request);
        IPage<PractitionerListVo> page = practitionerCatalogService.listByTroubleType(bo, userId);
        return Result.success(page);
    }

    @Operation(summary = "律师详情")
    @PostMapping("info")
    public Result<PractitionerInfoVo> info(@RequestBody @Validated PractitionerInfoBo bo,
                                           HttpServletRequest request) {
        Long userId = resolveOptionalUserId(request);
        return Result.success(practitionerCoreService.info(bo, userId));
    }

    @Operation(summary = "提交入驻/重新提交")
    @Login
    @PostMapping("apply")
    public Result<PractitionerApplyVo> apply(@RequestBody @Validated PractitionerApplyBo bo,
                                             @RequestAttribute("userId") Long userId) {
        return Result.success(practitionerCoreService.apply(bo, userId));
    }

    @Operation(summary = "已入驻律师更新报价")
    @Login
    @PostMapping("updatePrice")
    public Result<Void> updatePrice(@RequestBody @Validated PractitionerPriceUpdateBo bo,
                                    @RequestAttribute("userId") Long userId) {
        practitionerCoreService.updatePrice(bo, userId);
        return Result.success();
    }

    @Operation(summary = "我的入驻状态")
    @Login
    @GetMapping("myStatus")
    public Result<PractitionerMyStatusVo> myStatus(@RequestAttribute("userId") Long userId) {
        return Result.success(practitionerCoreService.myStatus(userId));
    }

    @Operation(summary = "我的入驻申请详情（表单回填）")
    @Login
    @GetMapping("myApply")
    public Result<PractitionerMyApplyVo> myApply(@RequestAttribute("userId") Long userId) {
        return Result.success(practitionerCoreService.myApply(userId));
    }

    @Operation(summary = "职称字典")
    @GetMapping("titleDict")
    public Result<List<PractitionerTitleDictGroupVo>> titleDict() {
        return Result.success(practitionerCoreService.titleDict());
    }

    @Operation(summary = "律师工作台汇总")
    @Login
    @GetMapping("workbench/summary")
    public Result<PractitionerWorkbenchSummaryVo> workbenchSummary(@RequestAttribute("userId") Long userId) {
        return Result.success(practitionerCoreService.workbenchSummary(userId));
    }

    @Operation(summary = "律师上下线")
    @Login
    @PostMapping("onlineStatus")
    public Result<Void> onlineStatus(@RequestBody @Validated PractitionerOnlineStatusBo bo,
                                     @RequestAttribute("userId") Long userId) {
        practitionerCoreService.updateOnlineStatus(bo, userId);
        return Result.success();
    }

    @Operation(summary = "我的粉丝列表（律师）")
    @Login
    @PostMapping("fans/page")
    public Result<IPage<PractitionerFanVo>> fansPage(@RequestBody @Validated PractitionerFansPageBo bo,
                                                     @RequestAttribute("userId") Long userId) {
        return Result.success(userFollowBizService.fansPage(bo, userId));
    }

    @Operation(summary = "我的评价（律师）")
    @Login
    @PostMapping("comment/page")
    public Result<IPage<EvaluateCommentVo>> commentPage(@RequestBody @Validated PractitionerCommentPageBo bo,
                                                       @RequestAttribute("userId") Long userId) {
        return Result.success(evaluateBizService.practitionerCommentPage(bo, userId));
    }

    @Operation(summary = "律师订单收入明细")
    @Login
    @PostMapping("income/page")
    public Result<IPage<PractitionerIncomeVo>> incomePage(@RequestBody @Validated PractitionerIncomePageBo bo,
                                                          @RequestAttribute("userId") Long userId) {
        return Result.success(practitionerIncomeService.page(bo, userId));
    }

    /**
     * 未登录可访问；有 token 时解析 userId 用于返回关注态
     */
    private Long resolveOptionalUserId(HttpServletRequest request) {
        Object loginUserId = request.getAttribute(AuthorizationInterceptor.USER_KEY);
        if (loginUserId instanceof Long) {
            return (Long) loginUserId;
        }
        String token = request.getHeader(jwtUtil.getHeader());
        if (StringUtils.isBlank(token)) {
            token = request.getParameter(jwtUtil.getHeader());
        }
        if (StringUtils.isBlank(token)) {
            return null;
        }
        Claims claims = jwtUtil.getClaimByToken(token);
        if (Objects.isNull(claims) || jwtUtil.isTokenExpired(claims.getExpiration())) {
            return null;
        }
        return Long.valueOf(claims.getSubject());
    }
}
