package com.sqx.app.wallet.pay.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.wallet.constants.WalletConstant;
import com.sqx.app.wallet.pay.WalletBalancePayService;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.app.wallet.wallet.domain.entity.UserWallet;
import com.sqx.app.wallet.wallet.domain.vo.UserWalletVo;
import com.sqx.common.core.exception.BizException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class WalletBalancePayServiceImpl implements WalletBalancePayService {

    @Resource
    private IUserWalletService iUserWalletService;
    @Resource
    private IUserWalletTransactionService iUserWalletTransactionService;

    @Override
    public UserWallet ensureWallet(Long userId) {
        UserWallet wallet = iUserWalletService.getOne(new LambdaQueryWrapper<UserWallet>()
                .eq(UserWallet::getUserId, userId)
                .last("LIMIT 1"));
        if (wallet != null) {
            if (wallet.getIncomeAmount() == null) {
                wallet.setIncomeAmount(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
            }
            return wallet;
        }
        UserWallet created = new UserWallet();
        created.setUserId(userId);
        created.setAmount(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        created.setIncomeAmount(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        try {
            iUserWalletService.save(created);
            return created;
        } catch (DuplicateKeyException ex) {
            return iUserWalletService.getOne(new LambdaQueryWrapper<UserWallet>()
                    .eq(UserWallet::getUserId, userId)
                    .last("LIMIT 1"));
        }
    }

    @Override
    public UserWalletVo getWallet(Long userId) {
        UserWallet wallet = ensureWallet(userId);
        UserWalletVo vo = new UserWalletVo();
        vo.setId(wallet.getId());
        vo.setUserId(wallet.getUserId());
        BigDecimal amount = wallet.getAmount() == null ? BigDecimal.ZERO : wallet.getAmount();
        BigDecimal income = wallet.getIncomeAmount() == null ? BigDecimal.ZERO : wallet.getIncomeAmount();
        vo.setAmount(amount.setScale(2, RoundingMode.HALF_UP));
        vo.setIncomeAmount(income.setScale(2, RoundingMode.HALF_UP));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void consume(Long userId, BigDecimal amount, int bizType, Long bizId, String title, String description) {
        consume(userId, amount, bizType, bizId, title, description, WalletConstant.DETAIL_ROLE_USER);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void consume(Long userId, BigDecimal amount, int bizType, Long bizId, String title, String description,
                        int detailRole) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        ensureWallet(userId);
        int rows = iUserWalletService.decr(userId, amount);
        if (rows <= 0) {
            throw new BizException("零钱余额不足");
        }
        saveTx(userId, amount, WalletConstant.TX_TYPE_EXPENSE, WalletConstant.DIRECTION_OUT,
                bizType, bizId, title, description, WalletConstant.WALLET_TYPE_CONSUME, detailRole);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void credit(Long userId, BigDecimal amount, int txType, int bizType, Long bizId,
                       String title, String description) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        ensureWallet(userId);
        iUserWalletService.incr(userId, amount);
        saveTx(userId, amount, txType, WalletConstant.DIRECTION_IN, bizType, bizId, title, description,
                WalletConstant.WALLET_TYPE_CONSUME, WalletConstant.DETAIL_ROLE_USER);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void creditIncome(Long userId, BigDecimal amount, int txType, int bizType, Long bizId,
                             String title, String description) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        ensureWallet(userId);
        iUserWalletService.incrIncome(userId, amount);
        saveTx(userId, amount, txType, WalletConstant.DIRECTION_IN, bizType, bizId, title, description,
                WalletConstant.WALLET_TYPE_INCOME, WalletConstant.DETAIL_ROLE_PRACTITIONER);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void consumeIncome(Long userId, BigDecimal amount, int bizType, Long bizId,
                              String title, String description) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        ensureWallet(userId);
        int rows = iUserWalletService.decrIncome(userId, amount);
        if (rows <= 0) {
            throw new BizException("可提现收益不足");
        }
        saveTx(userId, amount, WalletConstant.TX_TYPE_EXPENSE, WalletConstant.DIRECTION_OUT,
                bizType, bizId, title, description, WalletConstant.WALLET_TYPE_INCOME,
                WalletConstant.DETAIL_ROLE_PRACTITIONER);
    }

    private void saveTx(Long userId, BigDecimal amount, int txType, int direction, int bizType, Long bizId,
                        String title, String description, int walletType, int detailRole) {
        UserWalletTransaction tx = new UserWalletTransaction();
        tx.setUserId(userId);
        tx.setWalletType(walletType);
        tx.setDetailRole(detailRole);
        tx.setTransactionType(txType);
        tx.setAmount(amount);
        tx.setDirection(direction);
        tx.setBizType(bizType);
        tx.setBizId(bizId);
        tx.setStatus(WalletConstant.TX_STATUS_DONE);
        tx.setTitle(title);
        tx.setDescription(description);
        iUserWalletTransactionService.save(tx);
    }
}
