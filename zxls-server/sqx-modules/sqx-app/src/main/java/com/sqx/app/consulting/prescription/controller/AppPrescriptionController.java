package com.sqx.app.consulting.prescription.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.consulting.prescription.domain.bo.PrescriptionSaveBo;
import com.sqx.app.consulting.prescription.domain.vo.PrescriptionInfoVo;
import com.sqx.app.consulting.prescription.domain.vo.PrescriptionSaveVo;
import com.sqx.app.consulting.prescription.service.PrescriptionBizService;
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
 * 用户端-开处方（§4.12）
 */
@Tag(name = "用户端-开处方", description = "保存处方/按订单查详情")
@RestController
@RequestMapping("/app/prescription")
public class AppPrescriptionController {

    @Resource
    private PrescriptionBizService prescriptionBizService;

    @Operation(summary = "保存处方")
    @Login
    @PostMapping("save")
    public Result<PrescriptionSaveVo> save(@RequestBody PrescriptionSaveBo bo,
                                           @RequestAttribute("userId") Long userId) {
        return Result.success(prescriptionBizService.save(bo, userId));
    }

    @Operation(summary = "按订单查处方详情")
    @Login
    @GetMapping("getInfoByIndentId")
    public Result<PrescriptionInfoVo> getInfoByIndentId(@RequestParam Long indentId,
                                                         @RequestAttribute("userId") Long userId) {
        return Result.success(prescriptionBizService.getInfoByIndentId(indentId, userId));
    }
}
