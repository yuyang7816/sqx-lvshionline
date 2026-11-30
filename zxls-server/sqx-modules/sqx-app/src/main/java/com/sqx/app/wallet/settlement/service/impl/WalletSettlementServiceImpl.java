package com.sqx.app.wallet.settlement.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.consulting.indent.db.service.IIndentService;
import com.sqx.app.consulting.indent.domain.entity.Indent;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import com.sqx.app.wallet.constants.WalletConstant;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.app.wallet.wallet.domain.entity.UserWallet;
import com.sqx.app.wallet.settlement.service.WalletSettlementService;
import com.sqx.app.consulting.notice.support.SystemNoticePublisher;
import com.sqx.system.db.service.ISysConfigService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * 咨询订单结算入账
 */
@Slf4j
@Service
public class WalletSettlementServiceImpl implements WalletSettlementService {

    @Resource
    private IIndentService iIndentService;
    @Resource
    private IPractitionerService iPractitionerService;
    @Resource
    private IUserWalletService iUserWalletService;
    @Resource
    private IUserWalletTransactionService iUserWalletTransactionService;
    @Resource
    private ISysConfigService iSysConfigService;
    @Resource
    private SystemNoticePublisher systemNoticePublisher;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void settleAfterEvaluate(Indent indent) {
        if (indent == null || indent.getId() == null) {
            return;
        }
        Indent latest = iIndentService.getById(indent.getId());
        if (latest == null) {
            return;
        }
        if (Objects.equals(latest.getSettlementStatus(), WalletConstant.SETTLEMENT_DONE)) {
            return;
        }
        if (latest.getPayAmount() == null || latest.getPayAmount().compareTo(BigDecimal.ZERO) <= 0) {
            markSettled(latest.getId());
            return;
        }

        Practitioner practitioner = iPractitionerService.getById(latest.getPractitionerId());
        if (practitioner == null || practitioner.getUserId() == null) {
            log.warn("结算跳过：律师不存在 orderId={}", latest.getId());
            return;
        }

        long exists = iUserWalletTransactionService.count(new LambdaQueryWrapper<UserWalletTransaction>()
                .eq(UserWalletTransaction::getUserId, practitioner.getUserId())
                .eq(UserWalletTransaction::getWalletType, WalletConstant.WALLET_TYPE_INCOME)
                .eq(UserWalletTransaction::getBizType, WalletConstant.BIZ_TYPE_ORDER)
                .eq(UserWalletTransaction::getBizId, latest.getId()));
        if (exists > 0) {
            markSettled(latest.getId());
            return;
        }

        BigDecimal income = calcPractitionerIncome(latest.getPayAmount());
        ensureWallet(practitioner.getUserId());
        iUserWalletService.incrIncome(practitioner.getUserId(), income);
        saveIncomeTransaction(practitioner.getUserId(), latest.getId(), income, latest.getOrderNo());
        markSettled(latest.getId());
        systemNoticePublisher.notifySettlement(practitioner.getUserId(), latest.getOrderNo(), income, latest.getId());
    }

    private BigDecimal calcPractitionerIncome(BigDecimal payAmount) {
        String rateStr = iSysConfigService.getConfigValue(WalletConstant.PLATFORM_COMMISSION_RATE);
        if (StringUtils.isBlank(rateStr)) {
            rateStr = WalletConstant.DEFAULT_PLATFORM_COMMISSION_RATE;
        }
        BigDecimal platformRate = new BigDecimal(rateStr);
        if (platformRate.compareTo(BigDecimal.ZERO) < 0) {
            platformRate = BigDecimal.ZERO;
        }
        if (platformRate.compareTo(BigDecimal.ONE) > 0) {
            platformRate = BigDecimal.ONE;
        }
        return payAmount.multiply(BigDecimal.ONE.subtract(platformRate))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private void ensureWallet(Long userId) {
        UserWallet wallet = iUserWalletService.getOne(new LambdaQueryWrapper<UserWallet>()
                .eq(UserWallet::getUserId, userId));
        if (wallet != null) {
            return;
        }
        UserWallet created = new UserWallet();
        created.setUserId(userId);
        created.setAmount(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        created.setIncomeAmount(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        iUserWalletService.save(created);
    }

    private void saveIncomeTransaction(Long userId, Long orderId, BigDecimal amount, String orderNo) {
        UserWalletTransaction tx = new UserWalletTransaction();
        tx.setUserId(userId);
        tx.setWalletType(WalletConstant.WALLET_TYPE_INCOME);
        tx.setDetailRole(WalletConstant.DETAIL_ROLE_PRACTITIONER);
        tx.setTransactionType(WalletConstant.TX_TYPE_INCOME);
        tx.setAmount(amount);
        tx.setDirection(WalletConstant.DIRECTION_IN);
        tx.setBizType(WalletConstant.BIZ_TYPE_ORDER);
        tx.setBizId(orderId);
        tx.setStatus(WalletConstant.TX_STATUS_DONE);
        tx.setTitle("咨询订单收入");
        tx.setDescription(String.format("订单 %s 结算入账", StringUtils.defaultString(orderNo, String.valueOf(orderId))));
        iUserWalletTransactionService.save(tx);
    }

    private void markSettled(Long orderId) {
        Indent update = new Indent();
        update.setId(orderId);
        update.setSettlementStatus(WalletConstant.SETTLEMENT_DONE);
        iIndentService.updateById(update);
    }
}
