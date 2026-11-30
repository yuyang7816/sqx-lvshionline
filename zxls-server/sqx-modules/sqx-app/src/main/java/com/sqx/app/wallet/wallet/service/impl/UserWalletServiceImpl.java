package com.sqx.app.wallet.wallet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.wallet.constants.WalletConstant;
import com.sqx.app.wallet.pay.WalletBalancePayService;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.app.wallet.wallet.domain.bo.*;
import com.sqx.app.wallet.wallet.domain.entity.UserWallet;
import com.sqx.app.wallet.wallet.domain.vo.UserWalletVo;
import com.sqx.app.wallet.wallet.enums.Operator;
import com.sqx.app.wallet.wallet.service.UserWalletService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import com.sqx.common.shiro.utils.UserContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 用户钱包主表 服务实现类
 */
@Slf4j
@Service
public class UserWalletServiceImpl implements UserWalletService {

    @Resource
    private IUserWalletService iUserWalletService;
    @Resource
    private WalletBalancePayService walletBalancePayService;
    @Resource
    private IUserService iUserService;

    @Override
    public void saveInfo(UserWalletSaveBo userWalletSaveBo) {
        UserWallet userWallet = new UserWallet();
        BeanUtils.copyProperties(userWalletSaveBo, userWallet);
        iUserWalletService.save(userWallet);
    }

    @Override
    public IPage<UserWalletVo> pageInfo(UserWalletPageBo userWalletPageBo) {
        Page<UserWallet> initPage = PageUtil.initPage(userWalletPageBo.getPage(), userWalletPageBo.getLimit());

        QueryWrapper<UserWallet> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .orderByDesc(UserWallet::getCreateTime);

        IPage<UserWallet> iPage = iUserWalletService.page(initPage, queryWrapper);
        List<Long> userIds = iPage.getRecords().stream()
                .map(UserWallet::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, UserEntity> userMap = userIds.isEmpty()
                ? Collections.emptyMap()
                : iUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u, (a, b) -> a));
        List<UserWalletVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(iPage.getRecords())) {
            for (UserWallet record : iPage.getRecords()) {
                UserWalletVo vo = new UserWalletVo();
                BeanUtils.copyProperties(record, vo);
                UserEntity user = userMap.get(record.getUserId());
                if (user != null) {
                    vo.setPhone(user.getPhone());
                    vo.setUserName(user.getUserName());
                }
                voList.add(vo);
            }
        }

        return PageUtil.copyPage(iPage, voList);
    }

    @Override
    public UserWalletVo info(UserWalletInfoBo userWalletInfoBo) {
        UserWallet userWallet = iUserWalletService.getById(userWalletInfoBo.getId());
        if (Objects.isNull(userWallet)) {
            throw new BizException("信息不存在");
        }

        UserWalletVo vo = new UserWalletVo();
        BeanUtils.copyProperties(userWallet, vo);
        return vo;
    }

    @Override
    public void updateInfo(UserWalletUpdateBo userWalletUpdateBo) {
        UserWallet userWallet = new UserWallet();
        BeanUtils.copyProperties(userWalletUpdateBo, userWallet);
        iUserWalletService.updateById(userWallet);
    }

    @Override
    public void delete(UserWalletInfoBo userWalletInfoBo) {
        iUserWalletService.removeById(userWalletInfoBo.getId());
    }

    @Override
    public UserWalletVo wallet() {
        Long userId = UserContextHolder.getAppUserId();
        return walletBalancePayService.getWallet(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAmount(UserWalletUpdateAmountBo bo) {
        boolean incomeAccount = Objects.equals(bo.getAccountType(), WalletConstant.WALLET_TYPE_INCOME);
        String accountLabel = incomeAccount ? "收益余额" : "零钱余额";
        String title = StringUtils.defaultIfBlank(StringUtils.trimToNull(bo.getTitle()), "管理员调账");
        String remark = bo.getRemark().trim();
        String description = String.format("%s %s ¥%s，原因：%s",
                title,
                Objects.equals(bo.getOperator(), Operator.INCR.getValue()) ? "增加" : "减少",
                bo.getAmount().toPlainString(),
                remark);

        walletBalancePayService.ensureWallet(bo.getUserId());

        if (Objects.equals(Operator.INCR.getValue(), bo.getOperator())) {
            if (incomeAccount) {
                walletBalancePayService.creditIncome(
                        bo.getUserId(),
                        bo.getAmount(),
                        WalletConstant.TX_TYPE_ADMIN_ADJUST,
                        WalletConstant.BIZ_TYPE_ADMIN_ADJUST,
                        null,
                        title + "（增加" + accountLabel + "）",
                        description);
            } else {
                walletBalancePayService.credit(
                        bo.getUserId(),
                        bo.getAmount(),
                        WalletConstant.TX_TYPE_ADMIN_ADJUST,
                        WalletConstant.BIZ_TYPE_ADMIN_ADJUST,
                        null,
                        title + "（增加" + accountLabel + "）",
                        description);
            }
            return;
        }

        if (Objects.equals(Operator.DECR.getValue(), bo.getOperator())) {
            if (incomeAccount) {
                walletBalancePayService.consumeIncome(
                        bo.getUserId(),
                        bo.getAmount(),
                        WalletConstant.BIZ_TYPE_ADMIN_ADJUST,
                        null,
                        title + "（减少" + accountLabel + "）",
                        description);
            } else {
                walletBalancePayService.consume(
                        bo.getUserId(),
                        bo.getAmount(),
                        WalletConstant.BIZ_TYPE_ADMIN_ADJUST,
                        null,
                        title + "（减少" + accountLabel + "）",
                        description,
                        WalletConstant.DETAIL_ROLE_USER);
            }
            return;
        }

        log.error("不支持的操作: [{}]", bo.getOperator());
        throw new BizException("不支持的操作");
    }
}
