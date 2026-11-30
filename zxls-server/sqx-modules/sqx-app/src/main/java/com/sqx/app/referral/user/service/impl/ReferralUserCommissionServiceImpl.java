package com.sqx.app.referral.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.referral.commission.db.service.IReferralCommissionService;
import com.sqx.app.referral.commission.domain.entity.ReferralCommission;
import com.sqx.app.referral.commission.domain.vo.ReferralListVo;
import com.sqx.app.referral.user.db.service.IReferralUserCommissionService;
import com.sqx.app.referral.user.domain.bo.ReferralUserCommissionInfoBo;
import com.sqx.app.referral.user.domain.bo.ReferralUserCommissionPageBo;
import com.sqx.app.referral.user.domain.bo.ReferralUserCommissionUpdateBo;
import com.sqx.app.referral.user.domain.entity.ReferralUserCommission;
import com.sqx.app.referral.user.domain.vo.ReferralDataVo;
import com.sqx.app.referral.user.domain.vo.ReferralLawyerVo;
import com.sqx.app.referral.user.domain.vo.ReferralTeamUserVo;
import com.sqx.app.referral.user.domain.vo.ReferralUserCommissionPageVo;
import com.sqx.app.referral.user.domain.vo.ReferralUserCommissionVo;
import com.sqx.app.referral.user.service.ReferralUserCommissionService;
import com.sqx.app.utils.DateUtil;
import com.sqx.app.utils.model.StartAndEndTime;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import com.sqx.common.shiro.utils.UserContextHolder;
import com.sqx.system.db.service.ISysConfigService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 用户佣金 服务实现类
 *
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-08-04 14:44:53
 */
@Slf4j
@Service
public class ReferralUserCommissionServiceImpl implements ReferralUserCommissionService {

    @Resource
    private IReferralUserCommissionService iReferralUserCommissionService;
    @Resource
    private ISysConfigService iSysConfigService;
    @Resource
    private IUserService iUserService;
    @Resource
    private IReferralCommissionService iReferralCommissionService;

    @Override
    public ReferralUserCommissionVo info(Long userId) {
        ReferralUserCommission referralUserCommission = iReferralUserCommissionService.getOne(
                new LambdaQueryWrapper<ReferralUserCommission>().eq(ReferralUserCommission::getUserId, userId));
        if (Objects.isNull(referralUserCommission)) {
            referralUserCommission = new ReferralUserCommission();
            referralUserCommission.setUserId(userId);
            referralUserCommission.setCommission(BigDecimal.ZERO);
            iReferralUserCommissionService.save(referralUserCommission);
        }

        UserEntity user = iUserService.getById(userId);
        if (Objects.isNull(user)) {
            throw new BizException("用户不存在");
        }

        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(user.getInvitationCode())) {
            queryWrapper.lambda().eq(UserEntity::getSuperiorInvitationCode, user.getInvitationCode());
        } else {
            queryWrapper.lambda().eq(UserEntity::getUserId, -1L);
        }
        long inviteCount = iUserService.count(queryWrapper);
        long secondInviteCount = 0L;
        if (StringUtils.isNotBlank(user.getInvitationCode())) {
            secondInviteCount = iUserService.count(new LambdaQueryWrapper<UserEntity>()
                    .eq(UserEntity::getSecondInvitationCode, user.getInvitationCode()));
        }
        BigDecimal totalCommission = iReferralCommissionService.sumUserCommission(userId);
        String ruleDesc = null;
        try {
            ruleDesc = iSysConfigService.getConfigValue("biz_referral_rule_desc");
        } catch (Exception e) {
            log.warn("读取分销规则配置失败", e);
        }

        ReferralUserCommissionVo vo = new ReferralUserCommissionVo();
        BeanUtils.copyProperties(referralUserCommission, vo);
        vo.setInvitationCode(user.getInvitationCode());
        vo.setInviteCount(inviteCount);
        vo.setFirstInviteCount(inviteCount);
        vo.setSecondInviteCount(secondInviteCount);
        // 可提现分销收益以用户 inviteMoney 为准（提现会扣减）
        BigDecimal inviteMoney = user.getInviteMoney() != null ? user.getInviteMoney() : referralUserCommission.getCommission();
        vo.setCommission(inviteMoney != null ? inviteMoney : BigDecimal.ZERO);
        vo.setInviteMoney(inviteMoney != null ? inviteMoney : BigDecimal.ZERO);
        vo.setZhiRate(user.getZhiRate());
        vo.setFeiRate(user.getFeiRate());
        vo.setTotalCommission(totalCommission != null ? totalCommission : BigDecimal.ZERO);
        vo.setRuleDesc(ruleDesc);
        return vo;
    }

    @Override
    public IPage<ReferralUserCommissionPageVo> page(ReferralUserCommissionPageBo bo) {
        Page<ReferralUserCommission> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<ReferralUserCommission> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(bo.getKeyword())) {
            String keyword = bo.getKeyword().trim();
            List<Long> userIds = iUserService.list(new LambdaQueryWrapper<UserEntity>()
                            .like(UserEntity::getPhone, keyword)
                            .or().like(UserEntity::getUserName, keyword))
                    .stream().map(UserEntity::getUserId).collect(Collectors.toList());
            if (userIds.isEmpty()) {
                return PageUtil.copyPage(page, Collections.emptyList());
            }
            wrapper.in(ReferralUserCommission::getUserId, userIds);
        }
        wrapper.orderByDesc(ReferralUserCommission::getId);

        IPage<ReferralUserCommission> entityPage = iReferralUserCommissionService.page(page, wrapper);
        List<ReferralUserCommission> records = entityPage.getRecords();
        if (records.isEmpty()) {
            return PageUtil.copyPage(entityPage, Collections.emptyList());
        }
        List<Long> userIds = records.stream().map(ReferralUserCommission::getUserId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, UserEntity> userMap = iUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u, (a, b) -> a));

        List<ReferralUserCommissionPageVo> voList = new ArrayList<>(records.size());
        for (ReferralUserCommission item : records) {
            ReferralUserCommissionPageVo vo = new ReferralUserCommissionPageVo();
            vo.setId(item.getId());
            vo.setUserId(item.getUserId());
            vo.setCommission(item.getCommission());
            UserEntity user = userMap.get(item.getUserId());
            if (user != null) {
                vo.setUserName(user.getUserName());
                vo.setPhone(user.getPhone());
            }
            voList.add(vo);
        }
        return PageUtil.copyPage(entityPage, voList);
    }

    @Override
    public void updateInfo(ReferralUserCommissionUpdateBo referralUserCommissionUpdateBo) {
        ReferralUserCommission referralUserCommission = new ReferralUserCommission();
        BeanUtils.copyProperties(referralUserCommissionUpdateBo, referralUserCommission);
        iReferralUserCommissionService.updateById(referralUserCommission);

        // 同步用户分销收益
        if (referralUserCommissionUpdateBo.getUserId() != null
                && referralUserCommissionUpdateBo.getCommission() != null) {
            iUserService.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<UserEntity>()
                    .eq(UserEntity::getUserId, referralUserCommissionUpdateBo.getUserId())
                    .set(UserEntity::getInviteMoney, referralUserCommissionUpdateBo.getCommission()));
        }
    }

    @Override
    public void delete(ReferralUserCommissionInfoBo referralUserCommissionInfoBo) {
        iReferralUserCommissionService.removeById(referralUserCommissionInfoBo.getId());
    }

    @Override
    public void saveUserCommission(Long orderId) {
//        OmsOrder omsOrder = iOmsOrderService.getById(orderId);
//        if (Objects.isNull(omsOrder)) {
//            log.info("订单信息不存在, 不计算佣金");
//            return;
//        }
//
//        UserEntity userInfo = iUserService.getById(omsOrder.getUserId());
//        if (Objects.isNull(userInfo)) {
//            log.error("用户信息不存在，取消计算佣金");
//            return;
//        }
//
//        UserEntity inviteUserInfo = iUserService.getById(userInfo.getInviterId());
//        if (Objects.isNull(inviteUserInfo)) {
//            log.info("邀请用户不存在，不计算佣金");
//            return;
//        }
//
//        if (Objects.equals(2, inviteUserInfo.getStatus())) {
//            log.info("邀请用户被禁用，取消计算佣金");
//            return;
//        }
//
//        // 佣金比例
//        String commissionRateStr = iSysConfigService.getConfigValue("biz_referral_commission_rate");
//        BigDecimal commissionRate = new BigDecimal(commissionRateStr);
//
//        // 佣金
//        BigDecimal payAmount = omsOrder.getPayAmount();
//        BigDecimal commission = payAmount.multiply(commissionRate);
//
//        // 增加用户佣金
//        iReferralUserCommissionService.incr(inviteUserInfo.getUserId(), commission);
//
//        // 保存用户佣金信息
//        ReferralCommission referralCommission = new ReferralCommission();
//        referralCommission.setUserId(inviteUserInfo.getUserId());
//        referralCommission.setOrderId(orderId);
//        referralCommission.setRate(commissionRate);
//        referralCommission.setAmount(commission);
//        referralCommission.setType(1);
//        iReferralCommissionService.save(referralCommission);
    }

    @Override
    public ReferralDataVo referralData(Long userId) {
        UserEntity user = iUserService.getById(userId);
        if (Objects.isNull(user)) {
            throw new BizException("用户不存在");
        }

        // 邀请人数
        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(user.getInvitationCode())) {
            queryWrapper.lambda().eq(UserEntity::getSuperiorInvitationCode, user.getInvitationCode());
        } else {
            queryWrapper.lambda().eq(UserEntity::getUserId, -1L);
        }
        long count = iUserService.count(queryWrapper);

        // 佣金
        BigDecimal commission = iReferralCommissionService.sumUserCommission(userId);

        ReferralDataVo vo = new ReferralDataVo();
        vo.setNum(count);
        vo.setCommission(commission != null ? commission : BigDecimal.ZERO);
        vo.setInvitationCode(user.getInvitationCode());
        return vo;
    }

    @Override
    public IPage<ReferralTeamUserVo> referralUserList(Long userId, Integer level, Integer page, Integer limit) {
        int pageNo = page == null || page < 1 ? 1 : page;
        int pageSize = limit == null || limit < 1 ? 10 : Math.min(limit, 100);
        Page<UserEntity> pageParam = new Page<>(pageNo, pageSize);

        UserEntity user = iUserService.getById(userId);
        if (Objects.isNull(user)) {
            throw new BizException("用户不存在");
        }
        String code = user.getInvitationCode();
        if (StringUtils.isBlank(code)) {
            return PageUtil.copyPage(pageParam, Collections.emptyList());
        }

        int lv = level != null && level == 2 ? 2 : 1;
        LambdaQueryWrapper<UserEntity> wrapper = new LambdaQueryWrapper<>();
        if (lv == 2) {
            wrapper.eq(UserEntity::getSecondInvitationCode, code);
        } else {
            wrapper.eq(UserEntity::getSuperiorInvitationCode, code);
        }
        wrapper.orderByDesc(UserEntity::getCreateTime);
        IPage<UserEntity> entityPage = iUserService.page(pageParam, wrapper);
        List<ReferralTeamUserVo> vos = entityPage.getRecords().stream()
                .map(this::toTeamUserVo)
                .collect(Collectors.toList());
        return PageUtil.copyPage(entityPage, vos);
    }

    private ReferralTeamUserVo toTeamUserVo(UserEntity entity) {
        ReferralTeamUserVo vo = new ReferralTeamUserVo();
        if (entity == null) {
            return vo;
        }
        vo.setUserId(entity.getUserId());
        vo.setUserName(entity.getUserName());
        vo.setAvatar(entity.getAvatar());
        vo.setPhone(maskPhone(entity.getPhone()));
        vo.setSex(entity.getSex());
        vo.setAge(entity.getAge());
        vo.setCreateTime(entity.getCreateTime());
        return vo;
    }

    private String maskPhone(String phone) {
        if (StringUtils.isBlank(phone) || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    @Override
    public IPage<ReferralListVo> referralList(Long userId) {
        Page<ReferralCommission> page = new Page<>(1, 10);

        IPage<ReferralListVo> voIPage = iReferralCommissionService.referralList(page, userId);

        return voIPage;
    }

    @Override
    public ReferralLawyerVo lawyer() {
        ReferralCommission referralCommission = iReferralCommissionService.getByUserId(UserContextHolder.getAppUserId());
        if (Objects.isNull(referralCommission)) {
            log.error("用户[{}]资产不存在", UserContextHolder.getAppUserId());
            throw new BizException("用户资产不存在");
        }

        // 昨日收益
        StartAndEndTime startAndEndTime = DateUtil.getStartAndEndTime(LocalDate.now().plusDays(1));
        BigDecimal yesterdayEarn = iReferralCommissionService.sumAmount(UserContextHolder.getAppUserId(), startAndEndTime.getStartTime(), startAndEndTime.getEndTime());

        ReferralLawyerVo vo = new ReferralLawyerVo();
        vo.setAmount(referralCommission.getAmount());
        vo.setYesterdayEarn(yesterdayEarn);
        return vo;
    }
}
