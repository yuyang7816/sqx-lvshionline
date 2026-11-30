package com.sqx.app.consulting.follow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.consulting.common.enums.AuditStatus;
import com.sqx.app.consulting.common.enums.ConsultingBizError;
import com.sqx.app.consulting.follow.db.service.IUserFollowService;
import com.sqx.app.consulting.follow.domain.bo.FollowSaveFollowBo;
import com.sqx.app.consulting.follow.domain.bo.MyFollowListBo;
import com.sqx.app.consulting.follow.domain.bo.PractitionerFansPageBo;
import com.sqx.app.consulting.follow.domain.bo.UserFollowSaveBo;
import com.sqx.app.consulting.follow.domain.entity.UserFollow;
import com.sqx.app.consulting.follow.domain.vo.MyFollowListVo;
import com.sqx.app.consulting.follow.domain.vo.PractitionerFanVo;
import com.sqx.app.consulting.follow.domain.vo.UserFollowToggleVo;
import com.sqx.app.consulting.follow.service.UserFollowBizService;
import com.sqx.app.consulting.notice.support.SystemNoticePublisher;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerTroubleService;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import com.sqx.app.consulting.practitioner.domain.entity.PractitionerTrouble;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerTroubleTagVo;
import com.sqx.app.consulting.trouble.db.service.ITroubleService;
import com.sqx.app.consulting.trouble.domain.entity.Trouble;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 关注/粉丝业务实现（§4.4）
 */
@Service
public class UserFollowBizServiceImpl implements UserFollowBizService {

    @Resource
    private IUserFollowService iUserFollowService;
    @Resource
    private IPractitionerService iPractitionerService;
    @Resource
    private IPractitionerTroubleService iPractitionerTroubleService;
    @Resource
    private ITroubleService iTroubleService;
    @Resource
    private IUserService iUserService;
    @Resource
    private SystemNoticePublisher systemNoticePublisher;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserFollowToggleVo toggleFollow(UserFollowSaveBo bo, Long userId) {
        Long practitionerId = resolvePractitionerId(bo.getPractitionerId(), bo.getTargetUserId());
        return doToggleFollow(userId, practitionerId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserFollowToggleVo toggleFollowByUserId(FollowSaveFollowBo bo, Long userId) {
        if (bo.getByUserId() == null) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        Practitioner practitioner = findApprovedByUserId(bo.getByUserId());
        if (practitioner == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return doToggleFollow(userId, practitioner.getId());
    }

    @Override
    public IPage<MyFollowListVo> myFollowList(MyFollowListBo bo, Long userId) {
        Page<UserFollow> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        IPage<UserFollow> followPage = iUserFollowService.page(page, new QueryWrapper<UserFollow>().lambda()
                .eq(UserFollow::getUserId, userId)
                .orderByDesc(UserFollow::getCreateTime));
        List<MyFollowListVo> records = assembleMyFollowList(followPage.getRecords());
        return PageUtil.copyPage(followPage, records);
    }

    @Override
    public IPage<PractitionerFanVo> fansPage(PractitionerFansPageBo bo, Long userId) {
        Practitioner practitioner = requireApprovedPractitioner(userId);
        Page<UserFollow> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        IPage<UserFollow> followPage = iUserFollowService.page(page, new QueryWrapper<UserFollow>().lambda()
                .eq(UserFollow::getPractitionerId, practitioner.getId())
                .orderByDesc(UserFollow::getCreateTime));
        List<PractitionerFanVo> records = assembleFansList(followPage.getRecords());
        return PageUtil.copyPage(followPage, records);
    }

    private UserFollowToggleVo doToggleFollow(Long userId, Long practitionerId) {
        Practitioner practitioner = iPractitionerService.getById(practitionerId);
        if (practitioner == null || !AuditStatus.APPROVED.getCode().equals(practitioner.getAuditStatus())) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (Objects.equals(userId, practitioner.getUserId())) {
            throw new BizException("不能关注自己");
        }

        UserFollow existing = iUserFollowService.getOne(new QueryWrapper<UserFollow>().lambda()
                .eq(UserFollow::getUserId, userId)
                .eq(UserFollow::getPractitionerId, practitionerId)
                .last("LIMIT 1"));

        boolean followed;
        if (existing != null) {
            iUserFollowService.removeById(existing.getId());
            followed = false;
        } else {
            UserFollow follow = new UserFollow();
            follow.setUserId(userId);
            follow.setPractitionerId(practitionerId);
            iUserFollowService.save(follow);
            followed = true;
        }
        if (practitioner.getUserId() != null) {
            systemNoticePublisher.notifyFansChanged(practitioner.getUserId(), userId, followed);
        }

        long followCount = iUserFollowService.count(new QueryWrapper<UserFollow>().lambda()
                .eq(UserFollow::getPractitionerId, practitionerId));

        UserFollowToggleVo vo = new UserFollowToggleVo();
        vo.setFollow(followed);
        vo.setFollowCount(followCount);
        return vo;
    }

    private Long resolvePractitionerId(Long practitionerId, Long targetUserId) {
        if (practitionerId != null) {
            return practitionerId;
        }
        if (targetUserId != null) {
            Practitioner practitioner = findApprovedByUserId(targetUserId);
            if (practitioner == null) {
                throw new BizException(AppError.INFO_NOT_FOUND);
            }
            return practitioner.getId();
        }
        throw new BizException(AppError.VALIDATE_FAILED);
    }

    private Practitioner findApprovedByUserId(Long targetUserId) {
        return iPractitionerService.getOne(new QueryWrapper<Practitioner>().lambda()
                .eq(Practitioner::getUserId, targetUserId)
                .eq(Practitioner::getAuditStatus, AuditStatus.APPROVED.getCode())
                .last("LIMIT 1"));
    }

    private Practitioner requireApprovedPractitioner(Long userId) {
        Practitioner practitioner = iPractitionerService.getOne(new QueryWrapper<Practitioner>().lambda()
                .eq(Practitioner::getUserId, userId)
                .last("LIMIT 1"));
        if (practitioner == null || !AuditStatus.APPROVED.getCode().equals(practitioner.getAuditStatus())) {
            throw new BizException(ConsultingBizError.NOT_CERTIFIED_PRACTITIONER);
        }
        return practitioner;
    }

    private List<MyFollowListVo> assembleMyFollowList(List<UserFollow> follows) {
        if (CollectionUtils.isEmpty(follows)) {
            return new ArrayList<>();
        }
        List<Long> practitionerIds = follows.stream()
                .map(UserFollow::getPractitionerId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, Practitioner> practitionerMap = iPractitionerService.listByIds(practitionerIds).stream()
                .collect(Collectors.toMap(Practitioner::getId, p -> p, (a, b) -> a));
        Map<Long, List<PractitionerTroubleTagVo>> troubleTagMap = loadTroubleTags(practitionerIds);
        Map<Long, Long> followCountMap = loadFollowCountMap(practitionerIds);

        List<MyFollowListVo> result = new ArrayList<>(follows.size());
        for (UserFollow follow : follows) {
            Practitioner practitioner = practitionerMap.get(follow.getPractitionerId());
            if (practitioner == null) {
                continue;
            }
            MyFollowListVo vo = new MyFollowListVo();
            vo.setId(practitioner.getId());
            vo.setName(practitioner.getName());
            vo.setPractitionerName(practitioner.getName());
            vo.setAvatar(practitioner.getAvatar());
            vo.setPractitionerAvatar(practitioner.getAvatar());
            vo.setOnlineStatus(practitioner.getOnlineStatus());
            vo.setWorkYears(practitioner.getWorkYears());
            vo.setLicenseYear(practitioner.getWorkYears());
            vo.setProfessionalTitle(practitioner.getTitles());
            vo.setTroubles(troubleTagMap.getOrDefault(practitioner.getId(), Collections.emptyList()));
            Integer served = practitioner.getServiceCount() == null ? 0 : practitioner.getServiceCount();
            vo.setServiceCount(served);
            vo.setServed(served);
            vo.setFollowCount(followCountMap.getOrDefault(practitioner.getId(), 0L));
            vo.setScore(practitioner.getScore());
            vo.setFinalScore(practitioner.getScore());
            vo.setFollowTime(follow.getCreateTime());
            result.add(vo);
        }
        return result;
    }

    private List<PractitionerFanVo> assembleFansList(List<UserFollow> follows) {
        if (CollectionUtils.isEmpty(follows)) {
            return new ArrayList<>();
        }
        List<Long> userIds = follows.stream()
                .map(UserFollow::getUserId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, UserEntity> userMap = iUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u, (a, b) -> a));

        List<PractitionerFanVo> result = new ArrayList<>(follows.size());
        for (UserFollow follow : follows) {
            UserEntity user = userMap.get(follow.getUserId());
            PractitionerFanVo vo = new PractitionerFanVo();
            vo.setUserId(follow.getUserId());
            vo.setFollowTime(follow.getCreateTime());
            if (user != null) {
                vo.setUserName(user.getUserName());
                vo.setUserAvatar(user.getAvatar());
                vo.setSex(user.getSex());
                vo.setAge(user.getAge());
                vo.setIsVip(user.getIsVip() != null && user.getIsVip() == 1);
            }
            result.add(vo);
        }
        return result;
    }

    private Map<Long, Long> loadFollowCountMap(List<Long> practitionerIds) {
        List<UserFollow> follows = iUserFollowService.list(new QueryWrapper<UserFollow>().lambda()
                .in(UserFollow::getPractitionerId, practitionerIds));
        if (CollectionUtils.isEmpty(follows)) {
            return Collections.emptyMap();
        }
        return follows.stream()
                .collect(Collectors.groupingBy(UserFollow::getPractitionerId, Collectors.counting()));
    }

    private Map<Long, List<PractitionerTroubleTagVo>> loadTroubleTags(List<Long> practitionerIds) {
        List<PractitionerTrouble> relations = iPractitionerTroubleService.list(
                new QueryWrapper<PractitionerTrouble>().lambda()
                        .in(PractitionerTrouble::getPractitionerId, practitionerIds));
        if (CollectionUtils.isEmpty(relations)) {
            return Collections.emptyMap();
        }
        List<Long> troubleIds = relations.stream()
                .map(PractitionerTrouble::getTroubleId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, Trouble> troubleMap = iTroubleService.listByIds(troubleIds).stream()
                .collect(Collectors.toMap(Trouble::getId, t -> t, (a, b) -> a));

        Map<Long, List<PractitionerTroubleTagVo>> result = new HashMap<>();
        for (PractitionerTrouble relation : relations) {
            Trouble trouble = troubleMap.get(relation.getTroubleId());
            if (trouble == null) {
                continue;
            }
            PractitionerTroubleTagVo tag = new PractitionerTroubleTagVo();
            tag.setTroubleId(trouble.getId());
            tag.setTroubleName(trouble.getName());
            result.computeIfAbsent(relation.getPractitionerId(), k -> new ArrayList<>()).add(tag);
        }
        return result;
    }
}
