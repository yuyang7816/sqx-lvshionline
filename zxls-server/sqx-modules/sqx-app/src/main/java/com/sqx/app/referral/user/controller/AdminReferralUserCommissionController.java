package com.sqx.app.referral.user.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.referral.user.domain.bo.ReferralUserCommissionPageBo;
import com.sqx.app.referral.user.domain.bo.ReferralUserCommissionUpdateBo;
import com.sqx.app.referral.user.domain.bo.ReferralUserCommissionUserBo;
import com.sqx.app.referral.user.domain.vo.ReferralTeamUserVo;
import com.sqx.app.referral.user.domain.vo.ReferralUserCommissionPageVo;
import com.sqx.app.referral.user.domain.vo.ReferralUserCommissionVo;
import com.sqx.app.referral.user.service.ReferralUserCommissionService;
import com.sqx.common.core.domain.Result;
import com.sqx.common.mybatis.utils.PageUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Collections;

/**
 * 用户佣金 前端控制器
 *
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-08-04 14:44:53
 */
@Tag(name = "管理端-用户佣金", description = "管理端-用户佣金")
@RestController
@RequestMapping("/admin/referral/userCommission")
public class AdminReferralUserCommissionController {

    @Resource
    private ReferralUserCommissionService referralUserCommissionService;
    @Resource
    private IUserService iUserService;

    @Operation(summary = "分页")
    @PostMapping("page")
    public Result<IPage<ReferralUserCommissionPageVo>> page(
            @RequestBody @Validated ReferralUserCommissionPageBo bo) {
        return Result.success(referralUserCommissionService.page(bo));
    }

    @Operation(summary = "信息")
    @PostMapping("info")
    public Result<ReferralUserCommissionVo> info(@RequestBody @Validated ReferralUserCommissionUserBo bo) {
        ReferralUserCommissionVo vo = referralUserCommissionService.info(bo.getUserId());
        return Result.success(vo);
    }

    @Operation(summary = "更新")
    @PostMapping("update")
    public Result<Void> update(@RequestBody @Validated ReferralUserCommissionUpdateBo referralUserCommissionUpdateBo) {
        referralUserCommissionService.updateInfo(referralUserCommissionUpdateBo);
        return Result.success();
    }

    @Operation(summary = "分销团队成员（一/二级）")
    @PostMapping("team")
    public Result<IPage<ReferralTeamUserVo>> team(
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "phone", required = false) String phone,
            @RequestParam(value = "level", required = false, defaultValue = "1") Integer level,
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit) {
        Long resolvedUserId = userId;
        if (resolvedUserId == null && StringUtils.isNotBlank(phone)) {
            UserEntity user = iUserService.getOne(new LambdaQueryWrapper<UserEntity>()
                    .eq(UserEntity::getPhone, phone.trim())
                    .last("LIMIT 1"));
            if (user == null) {
                Page<ReferralTeamUserVo> emptyPage = PageUtil.initPage(Long.valueOf(page), Long.valueOf(limit));
                return Result.success(PageUtil.copyPage(emptyPage, Collections.emptyList()));
            }
            resolvedUserId = user.getUserId();
        }
        if (resolvedUserId == null) {
            Page<ReferralTeamUserVo> emptyPage = PageUtil.initPage(Long.valueOf(page), Long.valueOf(limit));
            return Result.success(PageUtil.copyPage(emptyPage, Collections.emptyList()));
        }
        return Result.success(referralUserCommissionService.referralUserList(resolvedUserId, level, page, limit));
    }
}
