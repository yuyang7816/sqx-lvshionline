package com.sqx.app.base.pay.record.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.pay.record.domain.bo.PayRecordPageBo;
import com.sqx.app.base.pay.record.domain.vo.PayRecordVo;
import com.sqx.app.base.pay.record.service.PayRecordService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Tag(name = "管理端-支付明细")
@RestController
@RequestMapping("/admin/payRecord")
public class AdminPayRecordController {

    @Resource
    private PayRecordService payRecordService;

    @Operation(summary = "支付/退款明细分页")
    @PostMapping("page")
    public Result<IPage<PayRecordVo>> page(@RequestBody PayRecordPageBo bo) {
        return Result.success(payRecordService.pageInfo(bo == null ? new PayRecordPageBo() : bo));
    }
}
