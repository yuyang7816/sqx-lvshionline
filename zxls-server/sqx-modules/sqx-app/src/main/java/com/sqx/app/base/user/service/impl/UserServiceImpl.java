package com.sqx.app.base.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.bo.DeleteUserBO;
import com.sqx.app.base.user.domain.bo.ForgetPasswordBO;
import com.sqx.app.base.user.domain.bo.ListUserBO;
import com.sqx.app.base.user.domain.bo.UpdateUserBO;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.user.domain.vo.AdminUserOverviewVo;
import com.sqx.app.base.user.domain.vo.UserVo;
import com.sqx.app.base.user.enums.UserStatus;
import com.sqx.app.base.user.service.UserProfileService;
import com.sqx.app.base.user.service.UserService;
import com.sqx.app.base.verifyCode.service.VerifyCodeService;
import com.sqx.app.consulting.indent.db.service.IIndentService;
import com.sqx.app.consulting.indent.domain.entity.Indent;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.app.wallet.wallet.domain.entity.UserWallet;
import com.sqx.app.referral.support.ReferralInviteBinder;
import com.sqx.app.referral.user.db.service.IReferralUserCommissionService;
import com.sqx.app.referral.user.domain.entity.ReferralUserCommission;
import com.sqx.common.core.domain.Result;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 用户业务服务
 */
@Service
public class UserServiceImpl implements UserService {

    @Resource
    private IUserService iUserService;
    @Resource
    private VerifyCodeService verifyCodeService;
    @Resource
    private UserProfileService userProfileService;
    @Resource
    private IPractitionerService iPractitionerService;
    @Resource
    private IUserWalletService iUserWalletService;
    @Resource
    private IIndentService iIndentService;
    @Resource
    private IReferralUserCommissionService iReferralUserCommissionService;
    @Resource
    private ReferralInviteBinder referralInviteBinder;

    @Override
    public Result<UserVo> info(Long userId) {
        UserEntity userEntity = iUserService.getById(userId);
        if (Objects.isNull(userEntity)) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }
        if (!UserStatus.ENABLE.getCode().equals(userEntity.getStatus())) {
            throw new BizException(AppError.ACCOUNT_ABNORMAL);
        }
        return Result.success(userProfileService.buildUserVo(userEntity));
    }

    @Override
    public Result<Void> forgetPassword(ForgetPasswordBO forgetPasswordBO) {
        UserEntity userEntity = iUserService.getById(forgetPasswordBO.getUserId());
        if (Objects.isNull(userEntity)) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }

        if (!verifyCodeService.verify(userEntity.getPhone(), forgetPasswordBO.getCode())) {
            throw new BizException(AppError.VERIFY_CODE_ERROR);
        }

        iUserService.update(new UserEntity(), new LambdaUpdateWrapper<UserEntity>()
                .eq(UserEntity::getUserId, forgetPasswordBO.getUserId())
                .set(UserEntity::getPassword, DigestUtils.md5Hex(forgetPasswordBO.getPassword()))
        );

        return Result.success();
    }

    @Override
    public Page<UserEntity> list(ListUserBO listUserBO) {
        Page<UserEntity> initPage = PageUtil.initPage(listUserBO.getPage(), listUserBO.getLimit());
        LocalDateTime now = LocalDateTime.now();

        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .like(StringUtils.isNotBlank(listUserBO.getPhone()), UserEntity::getPhone,
                        StringUtils.trim(listUserBO.getPhone()))
                .like(StringUtils.isNotBlank(listUserBO.getUsername()), UserEntity::getUserName,
                        StringUtils.trim(listUserBO.getUsername()))
                .eq(Objects.nonNull(listUserBO.getStatus()), UserEntity::getStatus, listUserBO.getStatus())
                .eq(Objects.nonNull(listUserBO.getUserType()), UserEntity::getUserType, listUserBO.getUserType());
        if (Objects.equals(listUserBO.getIsVip(), 1)) {
            queryWrapper.lambda()
                    .eq(UserEntity::getIsVip, 1)
                    .and(w -> w.isNull(UserEntity::getVipExpireTime)
                            .or()
                            .gt(UserEntity::getVipExpireTime, now));
        } else if (Objects.equals(listUserBO.getIsVip(), 0)) {
            queryWrapper.lambda().and(w -> w.isNull(UserEntity::getIsVip)
                    .or()
                    .ne(UserEntity::getIsVip, 1)
                    .or()
                    .le(UserEntity::getVipExpireTime, now));
        }
        queryWrapper.lambda().orderByDesc(UserEntity::getVipExpireTime).orderByDesc(UserEntity::getCreateTime);

        return iUserService.page(initPage, queryWrapper);
    }

    @Override
    public void update(Long userId, UpdateUserBO updateUserBO) {
        UserEntity userEntity = new UserEntity();
        userEntity.setUserId(userId);
        if (StringUtils.isNotBlank(updateUserBO.getUserName())) {
            userEntity.setUserName(updateUserBO.getUserName());
        }
        if (StringUtils.isNotBlank(updateUserBO.getAvatar())) {
            userEntity.setAvatar(updateUserBO.getAvatar());
        }
        if (Objects.nonNull(updateUserBO.getSex())) {
            userEntity.setSex(updateUserBO.getSex());
        }
        if (Objects.nonNull(updateUserBO.getAge())) {
            userEntity.setAge(updateUserBO.getAge());
        }
        if (Objects.nonNull(updateUserBO.getStatus())) {
            userEntity.setStatus(updateUserBO.getStatus());
        }
        if (StringUtils.isNotBlank(updateUserBO.getPhone())) {
            userEntity.setPhone(updateUserBO.getPhone());
        }
        if (Objects.nonNull(updateUserBO.getZhiRate())) {
            userEntity.setZhiRate(updateUserBO.getZhiRate());
        }
        if (Objects.nonNull(updateUserBO.getFeiRate())) {
            userEntity.setFeiRate(updateUserBO.getFeiRate());
        }
        if (Objects.nonNull(updateUserBO.getInviteMoney())) {
            userEntity.setInviteMoney(updateUserBO.getInviteMoney());
        }
        if (StringUtils.isNotBlank(updateUserBO.getSuperiorInvitationCode())) {
            UserEntity existing = iUserService.getById(userId);
            if (existing == null) {
                throw new BizException(AppError.USER_NOT_FOUND);
            }
            referralInviteBinder.rebindSuperior(existing, updateUserBO.getSuperiorInvitationCode());
            userEntity.setSuperiorInvitationCode(existing.getSuperiorInvitationCode());
            userEntity.setSecondInvitationCode(existing.getSecondInvitationCode());
        }
        iUserService.updateById(userEntity);

        // 管理端改分销收益时，同步佣金账户余额
        if (Objects.nonNull(updateUserBO.getInviteMoney())) {
            syncReferralCommissionBalance(userId, updateUserBO.getInviteMoney());
        }
    }

    private void syncReferralCommissionBalance(Long userId, java.math.BigDecimal inviteMoney) {
        ReferralUserCommission account = iReferralUserCommissionService.getByUserId(userId);
        if (account == null) {
            account = new ReferralUserCommission();
            account.setUserId(userId);
            account.setCommission(inviteMoney);
            iReferralUserCommissionService.save(account);
        } else {
            account.setCommission(inviteMoney);
            iReferralUserCommissionService.updateById(account);
        }
    }

    @Override
    public void updateAvatar(Long userId, String avatar) {
        if (StringUtils.isBlank(avatar)) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        iUserService.update(new UserEntity(), new LambdaUpdateWrapper<UserEntity>()
                .eq(UserEntity::getUserId, userId)
                .set(UserEntity::getAvatar, avatar));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void logOff(Long userId, String reason) {
        UserEntity userEntity = iUserService.getById(userId);
        if (Objects.isNull(userEntity)) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }
        UserEntity update = new UserEntity();
        update.setUserId(userId);
        update.setStatus(UserStatus.DISABLE.getCode());
        iUserService.updateById(update);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(DeleteUserBO deleteUserBO) {
        iUserService.removeById(deleteUserBO.getUserId());
    }

    @Override
    public AdminUserOverviewVo overview(Long userId) {
        UserEntity user = iUserService.getById(userId);
        if (user == null) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }

        AdminUserOverviewVo vo = new AdminUserOverviewVo();
        vo.setUserId(user.getUserId());
        vo.setUserName(user.getUserName());
        vo.setPhone(user.getPhone());
        vo.setAvatar(user.getAvatar());
        vo.setSex(user.getSex());
        vo.setAge(user.getAge());
        vo.setStatus(user.getStatus());
        vo.setOpenId(user.getOpenId());
        vo.setCreateTime(user.getCreateTime());
        vo.setIsVip(user.getIsVip());
        vo.setVipExpireTime(user.getVipExpireTime());
        vo.setPractitionerIsVip(user.getPractitionerIsVip());
        vo.setPractitionerVipExpireTime(user.getPractitionerVipExpireTime());
        vo.setInvitationCode(user.getInvitationCode());
        vo.setSuperiorInvitationCode(user.getSuperiorInvitationCode());
        vo.setSecondInvitationCode(user.getSecondInvitationCode());
        vo.setZhiRate(user.getZhiRate());
        vo.setFeiRate(user.getFeiRate());
        vo.setInviteMoney(user.getInviteMoney());
        vo.setOrderCount(iIndentService.count(new LambdaQueryWrapper<Indent>()
                .eq(Indent::getUserId, userId)));

        Practitioner practitioner = iPractitionerService.getOne(new LambdaQueryWrapper<Practitioner>()
                .eq(Practitioner::getUserId, userId)
                .last("LIMIT 1"));
        if (practitioner != null) {
            vo.setPractitionerId(practitioner.getId());
            vo.setAuditStatus(practitioner.getAuditStatus());
            vo.setPractitionerOrderCount(iIndentService.count(new LambdaQueryWrapper<Indent>()
                    .eq(Indent::getPractitionerId, practitioner.getId())));
        }

        UserWallet wallet = iUserWalletService.getOne(new LambdaQueryWrapper<UserWallet>()
                .eq(UserWallet::getUserId, userId)
                .last("LIMIT 1"));
        if (wallet != null) {
            vo.setWalletBalance(wallet.getAmount());
            vo.setIncomeBalance(wallet.getIncomeAmount());
        }
        return vo;
    }
}
