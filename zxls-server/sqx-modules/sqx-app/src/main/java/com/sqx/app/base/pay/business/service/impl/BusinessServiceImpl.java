package com.sqx.app.base.pay.business.service.impl;

import com.sqx.app.base.pay.business.service.BusinessService;
import com.sqx.app.base.pay.domain.BusinessParam;
import com.sqx.app.base.pay.enums.BusinessType;
import com.sqx.app.consulting.indent.domain.entity.Indent;
import com.sqx.app.consulting.indent.service.impl.IndentBizServiceImpl;
import com.sqx.app.vip.order.service.VipBizService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @author chengming
 * @since 2025/4/21
 */
@Slf4j
@Service
public class BusinessServiceImpl implements BusinessService {

    @Resource
    private IndentBizServiceImpl indentBizService;
    @Resource
    private VipBizService vipBizService;

    @Override
    public void process(BusinessParam param) {
        BusinessType businessType = BusinessType.fromCode(param.getBusinessType());
        if (businessType == BusinessType.VIP) {
            vipBizService.validatePayParam(param);
            return;
        }
        if (businessType == BusinessType.CONSULT_ORDER) {
            if (StringUtils.isBlank(param.getOrderNo())) {
                throw new com.sqx.common.core.exception.BizException("订单号不能为空");
            }
            Indent indent = indentBizService.requireUnpaidIndentByOrderNo(param.getOrderNo());
            if (param.getAmount() != null && indent.getPayAmount() != null
                    && param.getAmount().compareTo(indent.getPayAmount()) != 0) {
                throw new com.sqx.common.core.exception.BizException("订单金额不一致");
            }
            if (param.getUserId() != null && !Objects.equals(param.getUserId(), indent.getUserId())) {
                throw new com.sqx.common.core.exception.BizException("订单不属于当前用户");
            }
            indentBizService.buildConsultPayParam(indent, param);
            log.info("咨询订单支付校验通过 orderNo={}", param.getOrderNo());
            return;
        }
        log.info("支付业务处理 businessType={}", businessType.getCode());
    }
}
