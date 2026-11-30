package com.sqx.app.consulting.consultingProfile.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.consulting.consultingProfile.db.service.IConsultingProfileService;
import com.sqx.app.consulting.consultingProfile.domain.bo.ConsultingProfileAdminInfoBo;
import com.sqx.app.consulting.consultingProfile.domain.bo.ConsultingProfileAdminPageBo;
import com.sqx.app.consulting.consultingProfile.domain.entity.ConsultingProfile;
import com.sqx.app.consulting.consultingProfile.domain.vo.ConsultingProfileAdminVo;
import com.sqx.app.consulting.consultingProfile.service.ConsultingProfileAdminService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 管理端当事人档案服务实现
 */
@Service
public class ConsultingProfileAdminServiceImpl implements ConsultingProfileAdminService {

    @Resource
    private IConsultingProfileService iConsultingProfileService;
    @Resource
    private IUserService iUserService;

    @Override
    public IPage<ConsultingProfileAdminVo> page(ConsultingProfileAdminPageBo bo) {
        Page<ConsultingProfile> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<ConsultingProfile> wrapper = new LambdaQueryWrapper<>();
        if (bo.getUserId() != null) {
            wrapper.eq(ConsultingProfile::getUserId, bo.getUserId());
        }
        if (StringUtils.isNotBlank(bo.getKeyword())) {
            String keyword = bo.getKeyword().trim();
            wrapper.and(w -> w.like(ConsultingProfile::getName, keyword)
                    .or().like(ConsultingProfile::getPhone, keyword));
        }
        wrapper.orderByDesc(ConsultingProfile::getCreateTime);

        IPage<ConsultingProfile> entityPage = iConsultingProfileService.page(page, wrapper);
        return PageUtil.copyPage(entityPage, assembleVoList(entityPage.getRecords()));
    }

    @Override
    public ConsultingProfileAdminVo info(ConsultingProfileAdminInfoBo bo) {
        ConsultingProfile profile = requireProfile(bo.getId());
        List<ConsultingProfileAdminVo> voList = assembleVoList(Collections.singletonList(profile));
        return voList.isEmpty() ? null : voList.get(0);
    }

    private List<ConsultingProfileAdminVo> assembleVoList(List<ConsultingProfile> records) {
        if (CollectionUtils.isEmpty(records)) {
            return Collections.emptyList();
        }
        List<Long> userIds = records.stream().map(ConsultingProfile::getUserId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, UserEntity> userMap = userIds.isEmpty() ? Collections.emptyMap()
                : iUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u, (a, b) -> a));

        List<ConsultingProfileAdminVo> result = new ArrayList<>(records.size());
        for (ConsultingProfile profile : records) {
            result.add(toVo(profile, userMap.get(profile.getUserId())));
        }
        return result;
    }

    private ConsultingProfileAdminVo toVo(ConsultingProfile profile, UserEntity user) {
        ConsultingProfileAdminVo vo = new ConsultingProfileAdminVo();
        BeanUtils.copyProperties(profile, vo);
        if (user != null) {
            vo.setUserName(StringUtils.defaultIfBlank(user.getUserName(), user.getPhone()));
        }
        return vo;
    }

    private ConsultingProfile requireProfile(Long id) {
        ConsultingProfile profile = iConsultingProfileService.getById(id);
        if (profile == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return profile;
    }
}
