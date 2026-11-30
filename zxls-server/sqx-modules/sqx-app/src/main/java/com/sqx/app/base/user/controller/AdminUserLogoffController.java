package com.sqx.app.base.user.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.user.domain.bo.UserLogoffAuditBo;
import com.sqx.app.base.user.domain.bo.UserLogoffPageBo;
import com.sqx.app.base.user.domain.vo.UserLogoffRequestVo;
import com.sqx.app.base.user.service.UserLogoffAdminService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Tag(name = "管理端-注销审核", description = "用户注销申请审核")
@RestController
@RequestMapping("/admin/user/logoff")
public class AdminUserLogoffController {

    @Resource
    private UserLogoffAdminService userLogoffAdminService;

    @Operation(summary = "注销申请分页")
    @PostMapping("page")
    public Result<IPage<UserLogoffRequestVo>> page(@RequestBody @Validated UserLogoffPageBo bo) {
        return Result.success(userLogoffAdminService.page(bo));
    }

    @Operation(summary = "审核注销申请")
    @PostMapping("audit")
    public Result<Void> audit(@RequestBody @Validated UserLogoffAuditBo bo) {
        userLogoffAdminService.audit(bo);
        return Result.success();
    }
}
