package com.sqx.app.referral.withdraw.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.consulting.common.enums.ConsultingBizError;
import com.sqx.app.consulting.common.enums.WithdrawStatus;
import com.sqx.app.referral.constants.ReferralConstant;
import com.sqx.app.referral.withdraw.db.service.IWithdrawRecordService;
import com.sqx.app.referral.withdraw.db.service.IWithdrawalAccountService;
import com.sqx.app.referral.withdraw.domain.bo.*;
import com.sqx.app.referral.withdraw.domain.entity.WithdrawRecord;
import com.sqx.app.referral.withdraw.domain.entity.WithdrawalAccount;
import com.sqx.app.referral.withdraw.domain.vo.WithdrawRecordVo;
import com.sqx.app.referral.withdraw.service.WithdrawRecordService;
import com.sqx.app.consulting.notice.support.SystemNoticePublisher;
import com.sqx.app.wallet.constants.WalletConstant;
import com.sqx.app.wallet.support.AccountMaskUtil;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.app.wallet.wallet.domain.entity.UserWallet;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import com.sqx.system.db.service.ISysConfigService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 提现记录 服务实现类
 */
@Service
public class WithdrawRecordServiceImpl implements WithdrawRecordService {

    @Resource
    private IWithdrawRecordService iWithdrawRecordService;
    @Resource
    private ISysConfigService iSysConfigService;
    @Resource
    private IUserService iUserService;
    @Resource
    private IWithdrawalAccountService iWithdrawalAccountService;
    @Resource
    private IUserWalletService iUserWalletService;
    @Resource
    private IUserWalletTransactionService iUserWalletTransactionService;
    @Resource
    private SystemNoticePublisher systemNoticePublisher;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveInfo(WithdrawRecordSaveBo withdrawRecordSaveBo) {
        UserWallet userWallet = iUserWalletService.getOne(new LambdaQueryWrapper<UserWallet>()
                .eq(UserWallet::getUserId, withdrawRecordSaveBo.getUserId()));
        if (Objects.isNull(userWallet)) {
            throw new BizException(ConsultingBizError.INSUFFICIENT_BALANCE);
        }

        int walletType = resolveWalletType(withdrawRecordSaveBo.getWalletType());
        BigDecimal available = availableBalance(userWallet, walletType);
        if (withdrawRecordSaveBo.getAmount() == null
                || withdrawRecordSaveBo.getAmount().compareTo(available) > 0) {
            throw new BizException(ConsultingBizError.INSUFFICIENT_BALANCE);
        }

        String minAmount = iSysConfigService.getConfigValue(ReferralConstant.withdraw.SYS_WITHDRAW_MIN);
        if (StringUtils.isNotBlank(minAmount)
                && withdrawRecordSaveBo.getAmount().compareTo(new BigDecimal(minAmount)) < 0) {
            throw new BizException(ConsultingBizError.WITHDRAW_BELOW_MIN);
        }

        String maxAmount = iSysConfigService.getConfigValue(ReferralConstant.withdraw.SYS_WITHDRAW_MAX);
        if (StringUtils.isNotBlank(maxAmount)
                && withdrawRecordSaveBo.getAmount().compareTo(new BigDecimal(maxAmount)) > 0) {
            throw new BizException("最大提现金额为" + maxAmount);
        }

        WithdrawalAccount withdrawalAccount = iWithdrawalAccountService.getOne(new LambdaQueryWrapper<WithdrawalAccount>()
                .eq(WithdrawalAccount::getUserId, withdrawRecordSaveBo.getUserId())
                .eq(WithdrawalAccount::getType, withdrawRecordSaveBo.getAccountType()));
        if (Objects.isNull(withdrawalAccount)) {
            throw new BizException("请先绑定提现账户");
        }

        String serviceFeeRate = iSysConfigService.getConfigValue(ReferralConstant.withdraw.SYS_WITHDRAW_RATE);
        BigDecimal rate = StringUtils.isBlank(serviceFeeRate) ? BigDecimal.ZERO : new BigDecimal(serviceFeeRate);
        BigDecimal serviceFee = withdrawRecordSaveBo.getAmount().multiply(rate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal actualAmount = withdrawRecordSaveBo.getAmount().subtract(serviceFee).setScale(2, RoundingMode.HALF_UP);

        WithdrawRecord withdrawRecord = new WithdrawRecord();
        BeanUtils.copyProperties(withdrawRecordSaveBo, withdrawRecord);
        withdrawRecord.setWalletType(walletType);
        withdrawRecord.setActualAmount(actualAmount);
        withdrawRecord.setServiceFee(serviceFee);
        withdrawRecord.setStatus(WithdrawStatus.PENDING.getCode());
        iWithdrawRecordService.save(withdrawRecord);

        int affected = decrWallet(withdrawRecordSaveBo.getUserId(), withdrawRecordSaveBo.getAmount(), walletType);
        if (affected <= 0) {
            throw new BizException(ConsultingBizError.INSUFFICIENT_BALANCE);
        }
        saveWithdrawTransaction(withdrawRecordSaveBo.getUserId(), withdrawRecord.getId(),
                withdrawRecordSaveBo.getAmount(), walletType);
        systemNoticePublisher.notifyWithdrawSubmitted(withdrawRecordSaveBo.getUserId(),
                withdrawRecordSaveBo.getAmount(), withdrawRecord.getId());
    }

    @Override
    public IPage<WithdrawRecordVo> pageInfo(WithdrawRecordPageBo withdrawRecordPageBo) {
        Page<WithdrawRecord> initPage = PageUtil.initPage(withdrawRecordPageBo.getPage(), withdrawRecordPageBo.getLimit());

        QueryWrapper<WithdrawRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(Objects.nonNull(withdrawRecordPageBo.getUserId()), WithdrawRecord::getUserId, withdrawRecordPageBo.getUserId())
                .eq(Objects.nonNull(withdrawRecordPageBo.getWalletType()), WithdrawRecord::getWalletType, withdrawRecordPageBo.getWalletType())
                .orderByDesc(WithdrawRecord::getCreateTime);

        IPage<WithdrawRecord> iPage = iWithdrawRecordService.page(initPage, queryWrapper);
        List<WithdrawRecordVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(iPage.getRecords())) {
            for (WithdrawRecord record : iPage.getRecords()) {
                voList.add(toVo(record));
            }
        }

        return PageUtil.copyPage(iPage, voList);
    }

    @Override
    public WithdrawRecordVo info(WithdrawRecordInfoBo withdrawRecordInfoBo) {
        WithdrawRecord withdrawRecord = iWithdrawRecordService.getById(withdrawRecordInfoBo.getId());
        if (Objects.isNull(withdrawRecord)) {
            throw new BizException("信息不存在");
        }
        return toVo(withdrawRecord);
    }

    @Override
    public void updateInfo(WithdrawRecordUpdateBo withdrawRecordUpdateBo) {
        WithdrawRecord withdrawRecord = new WithdrawRecord();
        BeanUtils.copyProperties(withdrawRecordUpdateBo, withdrawRecord);
        iWithdrawRecordService.updateById(withdrawRecord);
    }

    @Override
    public void delete(WithdrawRecordInfoBo withdrawRecordInfoBo) {
        iWithdrawRecordService.removeById(withdrawRecordInfoBo.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void confirm(WithdrawRecordConfirmBo withdrawRecordConfirmBo) {
        WithdrawRecord withdrawRecord = iWithdrawRecordService.getById(withdrawRecordConfirmBo.getId());
        if (Objects.isNull(withdrawRecord)) {
            throw new BizException("提现信息不存在");
        }
        if (!WithdrawStatus.PENDING.getCode().equals(withdrawRecord.getStatus())) {
            throw new BizException("非法操作");
        }

        if (WithdrawStatus.SUCCESS.getCode().equals(withdrawRecordConfirmBo.getStatus())) {
            withdrawRecord.setStatus(WithdrawStatus.SUCCESS.getCode());
            withdrawRecord.setWithdrawTime(LocalDateTime.now());
            iWithdrawRecordService.updateById(withdrawRecord);
            systemNoticePublisher.notifyWithdrawSuccess(withdrawRecord.getUserId(),
                    withdrawRecord.getAmount(), withdrawRecord.getId());
            return;
        }

        if (WithdrawStatus.REJECTED.getCode().equals(withdrawRecordConfirmBo.getStatus())) {
            withdrawRecord.setStatus(WithdrawStatus.REJECTED.getCode());
            withdrawRecord.setReason(withdrawRecordConfirmBo.getReason());
            iWithdrawRecordService.updateById(withdrawRecord);

            int walletType = resolveWalletType(withdrawRecord.getWalletType());
            refundWallet(withdrawRecord.getUserId(), withdrawRecord.getAmount(), walletType);
            saveRefundTransaction(withdrawRecord.getUserId(), withdrawRecord.getId(),
                    withdrawRecord.getAmount(), walletType);
            systemNoticePublisher.notifyWithdrawRejected(withdrawRecord.getUserId(),
                    withdrawRecord.getAmount(), withdrawRecordConfirmBo.getReason(), withdrawRecord.getId());
            return;
        }

        throw new BizException("非法操作");
    }

    private WithdrawRecordVo toVo(WithdrawRecord record) {
        WithdrawRecordVo vo = new WithdrawRecordVo();
        BeanUtils.copyProperties(record, vo);
        vo.setAmount(normalizeAmount(record.getAmount()));

        WithdrawStatus status = WithdrawStatus.fromCode(record.getStatus());
        vo.setStatusText(status != null ? status.getDesc() : null);

        UserEntity userEntity = iUserService.getById(record.getUserId());
        if (Objects.nonNull(userEntity)) {
            vo.setUserEntity(userEntity);
        }

        WithdrawalAccount withdrawalAccount = iWithdrawalAccountService.getOne(new LambdaQueryWrapper<WithdrawalAccount>()
                .eq(WithdrawalAccount::getUserId, record.getUserId())
                .eq(WithdrawalAccount::getType, record.getAccountType()));
        if (Objects.nonNull(withdrawalAccount)) {
            vo.setWithdrawalAccount(withdrawalAccount);
            vo.setAccountMask(AccountMaskUtil.mask(withdrawalAccount.getAccountNumber()));
            vo.setAccountNumber(withdrawalAccount.getAccountNumber());
            vo.setPhone(withdrawalAccount.getAccountNumber());
        } else if (record.getAccountType() != null && record.getAccountType() == 1) {
            vo.setAccountMask("微信零钱");
        }
        return vo;
    }

    private int resolveWalletType(Integer walletType) {
        if (Objects.equals(walletType, WalletConstant.WALLET_TYPE_CONSUME)) {
            return WalletConstant.WALLET_TYPE_CONSUME;
        }
        return WalletConstant.WALLET_TYPE_INCOME;
    }

    private BigDecimal availableBalance(UserWallet wallet, int walletType) {
        if (walletType == WalletConstant.WALLET_TYPE_CONSUME) {
            return normalizeAmount(wallet.getAmount());
        }
        return normalizeAmount(wallet.getIncomeAmount());
    }

    private int decrWallet(Long userId, BigDecimal amount, int walletType) {
        UserWallet wallet = iUserWalletService.getOne(new LambdaQueryWrapper<UserWallet>()
                .eq(UserWallet::getUserId, userId));
        if (wallet == null || availableBalance(wallet, walletType).compareTo(amount) < 0) {
            return 0;
        }
        if (walletType == WalletConstant.WALLET_TYPE_CONSUME) {
            return iUserWalletService.decr(userId, amount);
        }
        return iUserWalletService.decrIncome(userId, amount);
    }

    private void refundWallet(Long userId, BigDecimal amount, int walletType) {
        if (walletType == WalletConstant.WALLET_TYPE_CONSUME) {
            iUserWalletService.incr(userId, amount);
            return;
        }
        iUserWalletService.incrIncome(userId, amount);
    }

    private void saveWithdrawTransaction(Long userId, Long withdrawId, BigDecimal amount, int walletType) {
        int detailRole = walletType == WalletConstant.WALLET_TYPE_INCOME
                ? WalletConstant.DETAIL_ROLE_PRACTITIONER
                : WalletConstant.DETAIL_ROLE_USER;
        UserWalletTransaction tx = new UserWalletTransaction();
        tx.setUserId(userId);
        tx.setWalletType(walletType);
        tx.setDetailRole(detailRole);
        tx.setTransactionType(WalletConstant.TX_TYPE_EXPENSE);
        tx.setAmount(amount);
        tx.setDirection(WalletConstant.DIRECTION_OUT);
        tx.setBizType(WalletConstant.BIZ_TYPE_WITHDRAW);
        tx.setBizId(withdrawId);
        tx.setStatus(WalletConstant.TX_STATUS_DONE);
        tx.setTitle(walletType == WalletConstant.WALLET_TYPE_CONSUME ? "零钱提现" : "收益提现");
        tx.setDescription(walletType == WalletConstant.WALLET_TYPE_CONSUME
                ? "消费零钱提现，等待审核"
                : "律师收益提现，等待审核");
        iUserWalletTransactionService.save(tx);
    }

    private void saveRefundTransaction(Long userId, Long withdrawId, BigDecimal amount, int walletType) {
        int detailRole = walletType == WalletConstant.WALLET_TYPE_INCOME
                ? WalletConstant.DETAIL_ROLE_PRACTITIONER
                : WalletConstant.DETAIL_ROLE_USER;
        UserWalletTransaction tx = new UserWalletTransaction();
        tx.setUserId(userId);
        tx.setWalletType(walletType);
        tx.setDetailRole(detailRole);
        tx.setTransactionType(WalletConstant.TX_TYPE_REFUND);
        tx.setAmount(amount);
        tx.setDirection(WalletConstant.DIRECTION_IN);
        tx.setBizType(WalletConstant.BIZ_TYPE_WITHDRAW);
        tx.setBizId(withdrawId);
        tx.setStatus(WalletConstant.TX_STATUS_DONE);
        tx.setTitle("提现驳回退回");
        tx.setDescription(walletType == WalletConstant.WALLET_TYPE_CONSUME
                ? "提现审核驳回，零钱已退回"
                : "提现审核驳回，收益已退回");
        iUserWalletTransactionService.save(tx);
    }

    private BigDecimal normalizeAmount(BigDecimal amount) {
        if (amount == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
