package com.sqx.app.consulting.consultingProfile.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.consulting.consultingProfile.domain.bo.ConsultingProfileDeleteBo;
import com.sqx.app.consulting.consultingProfile.domain.bo.ConsultingProfileInfoBo;
import com.sqx.app.consulting.consultingProfile.domain.bo.ConsultingProfilePageBo;
import com.sqx.app.consulting.consultingProfile.domain.bo.ConsultingProfileSaveBo;
import com.sqx.app.consulting.consultingProfile.domain.bo.ConsultingProfileUpdateBo;
import com.sqx.app.consulting.consultingProfile.domain.vo.ConsultingProfileSaveVo;
import com.sqx.app.consulting.consultingProfile.domain.vo.ConsultingProfileVo;
import com.sqx.app.consulting.consultingProfile.service.ConsultingProfileBizService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 用户端-当事人档案（§4.6）
 */
@Tag(name = "用户端-当事人档案", description = "当事人档案 CRUD")
@RestController
@RequestMapping("/app/consultingProfile")
public class AppConsultingProfileController {

    @Resource
    private ConsultingProfileBizService consultingProfileBizService;

    @Operation(summary = "档案分页列表")
    @Login
    @PostMapping("page")
    public Result<IPage<ConsultingProfileVo>> page(@RequestBody ConsultingProfilePageBo bo,
                                                    @RequestAttribute("userId") Long userId) {
        return Result.success(consultingProfileBizService.page(bo, userId));
    }

    @Operation(summary = "新增档案")
    @Login
    @PostMapping("save")
    public Result<ConsultingProfileSaveVo> save(@RequestBody ConsultingProfileSaveBo bo,
                                                 @RequestAttribute("userId") Long userId) {
        return Result.success(consultingProfileBizService.save(bo, userId));
    }

    @Operation(summary = "更新档案")
    @Login
    @PostMapping("update")
    public Result<Void> update(@RequestBody ConsultingProfileUpdateBo bo,
                               @RequestAttribute("userId") Long userId) {
        consultingProfileBizService.update(bo, userId);
        return Result.success();
    }

    @Operation(summary = "删除档案")
    @Login
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody ConsultingProfileDeleteBo bo,
                               @RequestAttribute("userId") Long userId) {
        consultingProfileBizService.delete(bo, userId);
        return Result.success();
    }

    @Operation(summary = "档案详情")
    @Login
    @PostMapping("info")
    public Result<ConsultingProfileVo> info(@RequestBody ConsultingProfileInfoBo bo,
                                             @RequestAttribute("userId") Long userId) {
        return Result.success(consultingProfileBizService.info(bo, userId));
    }
}
