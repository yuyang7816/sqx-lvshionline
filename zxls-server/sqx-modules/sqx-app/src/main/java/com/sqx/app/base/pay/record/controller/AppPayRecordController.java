package com.sqx.app.base.pay.record.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.base.pay.record.PayRecordConstant;
import com.sqx.app.base.pay.record.domain.bo.PayRecordPageBo;
import com.sqx.app.base.pay.record.domain.vo.PayRecordVo;
import com.sqx.app.base.pay.record.service.PayRecordService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Tag(name = "用户端-支付明细")
@RestController
@RequestMapping("/app/payRecord")
public class AppPayRecordController {

    @Resource
    private PayRecordService payRecordService;

    @Login
    @Operation(summary = "我的支付明细（默认仅成功：支付/充值/退款）")
    @PostMapping("page")
    public Result<IPage<PayRecordVo>> page(@RequestAttribute("userId") Long userId,
                                           @RequestBody PayRecordPageBo bo) {
        if (bo == null) {
            bo = new PayRecordPageBo();
        }
        bo.setUserId(userId);
        // 用户端明细默认只展示成功记录（支付扣款、充值、退款），不展示处理中、失败
        if (bo.getStatus() == null) {
            bo.setStatus(PayRecordConstant.STATUS_SUCCESS);
        }
        return Result.success(payRecordService.pageInfo(bo));
    }
}
