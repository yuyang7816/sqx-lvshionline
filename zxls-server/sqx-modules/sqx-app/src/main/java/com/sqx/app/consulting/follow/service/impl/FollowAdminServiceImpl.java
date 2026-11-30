package com.sqx.app.consulting.follow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.consulting.follow.db.service.IUserFollowService;
import com.sqx.app.consulting.follow.domain.bo.FollowAdminPageBo;
import com.sqx.app.consulting.follow.domain.entity.UserFollow;
import com.sqx.app.consulting.follow.domain.vo.FollowAdminVo;
import com.sqx.app.consulting.follow.service.FollowAdminService;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class FollowAdminServiceImpl implements FollowAdminService {

    @Resource
    private IUserFollowService iUserFollowService;
    @Resource
    private IUserService iUserService;
    @Resource
    private IPractitionerService iPractitionerService;

    @Override
    public IPage<FollowAdminVo> page(FollowAdminPageBo bo) {
        Page<UserFollow> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<UserFollow> wrapper = new LambdaQueryWrapper<>();
        if (bo.getUserId() != null) {
            wrapper.eq(UserFollow::getUserId, bo.getUserId());
        }
        if (bo.getPractitionerId() != null) {
            wrapper.eq(UserFollow::getPractitionerId, bo.getPractitionerId());
        }
        if (StringUtils.isNotBlank(bo.getPhone())) {
            UserEntity user = iUserService.getOne(new LambdaQueryWrapper<UserEntity>()
                    .eq(UserEntity::getPhone, bo.getPhone().trim())
                    .last("LIMIT 1"));
            if (user == null) {
                return PageUtil.copyPage(page, new ArrayList<>());
            }
            wrapper.eq(UserFollow::getUserId, user.getUserId());
        }
        wrapper.orderByDesc(UserFollow::getId);
        IPage<UserFollow> entityPage = iUserFollowService.page(page, wrapper);

        List<Long> userIds = entityPage.getRecords().stream()
                .map(UserFollow::getUserId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<Long> practitionerIds = entityPage.getRecords().stream()
                .map(UserFollow::getPractitionerId).filter(Objects::nonNull).distinct().collect(Collectors.toList());

        Map<Long, UserEntity> userMap = userIds.isEmpty() ? Collections.emptyMap()
                : iUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u, (a, b) -> a));
        Map<Long, Practitioner> practitionerMap = practitionerIds.isEmpty() ? Collections.emptyMap()
                : iPractitionerService.listByIds(practitionerIds).stream()
                .collect(Collectors.toMap(Practitioner::getId, p -> p, (a, b) -> a));

        List<FollowAdminVo> vos = new ArrayList<>();
        for (UserFollow follow : entityPage.getRecords()) {
            FollowAdminVo vo = new FollowAdminVo();
            vo.setId(follow.getId());
            vo.setUserId(follow.getUserId());
            vo.setPractitionerId(follow.getPractitionerId());
            vo.setCreateTime(follow.getCreateTime());
            UserEntity user = userMap.get(follow.getUserId());
            if (user != null) {
                vo.setUserName(user.getUserName());
                vo.setPhone(user.getPhone());
                vo.setUserAvatar(user.getAvatar());
            }
            Practitioner practitioner = practitionerMap.get(follow.getPractitionerId());
            if (practitioner != null) {
                vo.setPractitionerName(practitioner.getName());
                vo.setPractitionerAvatar(practitioner.getAvatar());
            }
            vos.add(vo);
        }
        return PageUtil.copyPage(entityPage, vos);
    }
}
