package com.sqx.app.base.pay.record.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.pay.record.PayRecordConstant;
import com.sqx.app.base.pay.record.db.service.IPayRecordService;
import com.sqx.app.base.pay.record.domain.bo.PayRecordPageBo;
import com.sqx.app.base.pay.record.domain.entity.PayRecord;
import com.sqx.app.base.pay.record.domain.vo.PayRecordVo;
import com.sqx.app.base.pay.record.service.PayRecordService;
import com.sqx.app.base.pay.support.PayChannelSupport;
import com.sqx.app.wallet.constants.WalletConstant;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class PayRecordServiceImpl implements PayRecordService {

    @Resource
    private IPayRecordService iPayRecordService;

    @Override
    public PayRecord createOrUpdatePendingPay(Long userId, String bizType, Long bizId, String orderNo,
                                              String channel, String tradeType, BigDecimal amount) {
        return createOrUpdatePendingPay(userId, bizType, bizId, orderNo, channel, tradeType, amount,
                WalletConstant.DETAIL_ROLE_USER);
    }

    @Override
    public PayRecord createOrUpdatePendingPay(Long userId, String bizType, Long bizId, String orderNo,
                                              String channel, String tradeType, BigDecimal amount, Integer detailRole) {
        int role = detailRole == null ? WalletConstant.DETAIL_ROLE_USER : detailRole;
        PayRecord existing = iPayRecordService.getOne(new LambdaQueryWrapper<PayRecord>()
                .eq(PayRecord::getOrderNo, orderNo)
                .eq(PayRecord::getRecordType, PayRecordConstant.RECORD_PAY)
                .last("LIMIT 1"));
        if (existing != null) {
            existing.setChannel(channel);
            existing.setTradeType(tradeType);
            existing.setAmount(amount);
            existing.setStatus(PayRecordConstant.STATUS_PENDING);
            existing.setUserId(userId);
            existing.setBizType(bizType);
            existing.setBizId(bizId);
            existing.setDetailRole(role);
            iPayRecordService.updateById(existing);
            return existing;
        }
        PayRecord record = new PayRecord();
        record.setUserId(userId);
        record.setDetailRole(role);
        record.setBizType(bizType);
        record.setBizId(bizId);
        record.setOrderNo(orderNo);
        record.setChannel(channel);
        record.setTradeType(tradeType);
        record.setRecordType(PayRecordConstant.RECORD_PAY);
        record.setAmount(amount);
        record.setStatus(PayRecordConstant.STATUS_PENDING);
        iPayRecordService.save(record);
        return record;
    }

    @Override
    public void markPaySuccess(String orderNo, String channel, String tradeNo) {
        PayRecord record = iPayRecordService.getOne(new LambdaQueryWrapper<PayRecord>()
                .eq(PayRecord::getOrderNo, orderNo)
                .eq(PayRecord::getRecordType, PayRecordConstant.RECORD_PAY)
                .last("LIMIT 1"));
        if (record == null) {
            return;
        }
        record.setStatus(PayRecordConstant.STATUS_SUCCESS);
        if (StringUtils.isNotBlank(channel)) {
            record.setChannel(channel);
        }
        record.setTradeNo(tradeNo);
        iPayRecordService.updateById(record);
    }

    @Override
    public void markPayFail(String orderNo) {
        PayRecord record = iPayRecordService.getOne(new LambdaQueryWrapper<PayRecord>()
                .eq(PayRecord::getOrderNo, orderNo)
                .eq(PayRecord::getRecordType, PayRecordConstant.RECORD_PAY)
                .eq(PayRecord::getStatus, PayRecordConstant.STATUS_PENDING)
                .last("LIMIT 1"));
        if (record == null) {
            return;
        }
        record.setStatus(PayRecordConstant.STATUS_FAIL);
        iPayRecordService.updateById(record);
    }

    @Override
    public PayRecord saveRefundSuccess(Long userId, String bizType, Long bizId, String orderNo, String refundNo,
                                       String channel, BigDecimal amount, String tradeNo) {
        PayRecord record = new PayRecord();
        record.setUserId(userId);
        record.setDetailRole(WalletConstant.DETAIL_ROLE_USER);
        record.setBizType(bizType);
        record.setBizId(bizId);
        record.setOrderNo(orderNo);
        record.setRefundNo(refundNo);
        record.setChannel(channel);
        record.setRecordType(PayRecordConstant.RECORD_REFUND);
        record.setAmount(amount);
        record.setStatus(PayRecordConstant.STATUS_SUCCESS);
        record.setTradeNo(tradeNo);
        iPayRecordService.save(record);
        return record;
    }

    @Override
    public PayRecord findPendingRecharge(String orderNo) {
        return iPayRecordService.getOne(new LambdaQueryWrapper<PayRecord>()
                .eq(PayRecord::getOrderNo, orderNo)
                .eq(PayRecord::getBizType, PayRecordConstant.BIZ_RECHARGE)
                .eq(PayRecord::getRecordType, PayRecordConstant.RECORD_PAY)
                .last("LIMIT 1"));
    }

    @Override
    public IPage<PayRecordVo> pageInfo(PayRecordPageBo bo) {
        Page<PayRecord> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<PayRecord> wrapper = new LambdaQueryWrapper<PayRecord>()
                .eq(bo.getUserId() != null, PayRecord::getUserId, bo.getUserId())
                .eq(bo.getDetailRole() != null, PayRecord::getDetailRole, bo.getDetailRole())
                .eq(StringUtils.isNotBlank(bo.getBizType()), PayRecord::getBizType, bo.getBizType())
                .eq(StringUtils.isNotBlank(bo.getChannel()), PayRecord::getChannel, bo.getChannel())
                .eq(bo.getRecordType() != null, PayRecord::getRecordType, bo.getRecordType())
                .eq(bo.getStatus() != null, PayRecord::getStatus, bo.getStatus())
                .eq(StringUtils.isNotBlank(bo.getOrderNo()), PayRecord::getOrderNo, bo.getOrderNo())
                .ge(bo.getCreateTimeStart() != null, PayRecord::getCreateTime, bo.getCreateTimeStart())
                .lt(bo.getCreateTimeEnd() != null, PayRecord::getCreateTime, bo.getCreateTimeEnd())
                .orderByDesc(PayRecord::getCreateTime);
        IPage<PayRecord> entityPage = iPayRecordService.page(page, wrapper);
        List<PayRecordVo> voList = new ArrayList<>();
        for (PayRecord record : entityPage.getRecords()) {
            PayRecordVo vo = new PayRecordVo();
            BeanUtils.copyProperties(record, vo);
            vo.setChannelText(PayChannelSupport.channelText(record.getChannel()));
            vo.setRecordTypeText(recordTypeText(record));
            vo.setStatusText(statusText(record.getStatus()));
            voList.add(vo);
        }
        return PageUtil.copyPage(entityPage, voList);
    }

    private String recordTypeText(PayRecord record) {
        if (record == null) {
            return "支付";
        }
        boolean refund = record.getRecordType() != null
                && record.getRecordType() == PayRecordConstant.RECORD_REFUND;
        String biz = record.getBizType();
        if (PayRecordConstant.BIZ_RECHARGE.equals(biz)) {
            return refund ? "充值退款" : "零钱充值";
        }
        if (PayRecordConstant.BIZ_VIP.equals(biz)) {
            return refund ? "会员退款" : "购买会员";
        }
        if (PayRecordConstant.BIZ_INDENT.equals(biz)) {
            return refund ? "订单退款" : "订单支付";
        }
        return refund ? "退款" : "支付";
    }

    private String statusText(Integer status) {
        if (status == null) {
            return "";
        }
        if (status == PayRecordConstant.STATUS_SUCCESS) {
            return "成功";
        }
        if (status == PayRecordConstant.STATUS_FAIL) {
            return "失败";
        }
        return "处理中";
    }
}
