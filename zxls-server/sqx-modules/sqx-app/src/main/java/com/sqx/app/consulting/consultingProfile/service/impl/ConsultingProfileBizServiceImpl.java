package com.sqx.app.consulting.consultingProfile.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.consulting.consultingProfile.db.service.IConsultingProfileService;
import com.sqx.app.consulting.consultingProfile.domain.bo.ConsultingProfileDeleteBo;
import com.sqx.app.consulting.consultingProfile.domain.bo.ConsultingProfileInfoBo;
import com.sqx.app.consulting.consultingProfile.domain.bo.ConsultingProfilePageBo;
import com.sqx.app.consulting.consultingProfile.domain.bo.ConsultingProfileSaveBo;
import com.sqx.app.consulting.consultingProfile.domain.bo.ConsultingProfileUpdateBo;
import com.sqx.app.consulting.consultingProfile.domain.entity.ConsultingProfile;
import com.sqx.app.consulting.consultingProfile.domain.vo.ConsultingProfileSaveVo;
import com.sqx.app.consulting.consultingProfile.domain.vo.ConsultingProfileVo;
import com.sqx.app.consulting.consultingProfile.service.ConsultingProfileBizService;
import com.sqx.common.core.enums.SystemErrorCode;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 当事人档案业务实现（§4.6）
 */
@Service
public class ConsultingProfileBizServiceImpl implements ConsultingProfileBizService {

    @Resource
    private IConsultingProfileService iConsultingProfileService;

    @Override
    public IPage<ConsultingProfileVo> page(ConsultingProfilePageBo bo, Long userId) {
        Page<ConsultingProfile> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<ConsultingProfile> wrapper = new LambdaQueryWrapper<ConsultingProfile>()
                .eq(ConsultingProfile::getUserId, userId)
                .orderByDesc(ConsultingProfile::getId);
        IPage<ConsultingProfile> entityPage = iConsultingProfileService.page(page, wrapper);
        List<ConsultingProfileVo> voList = entityPage.getRecords().stream()
                .map(this::toVo)
                .collect(Collectors.toList());
        return PageUtil.copyPage(entityPage, voList);
    }

    @Override
    public ConsultingProfileSaveVo save(ConsultingProfileSaveBo bo, Long userId) {
        validateSaveRequired(bo.getName(), bo.getSex(), bo.getAge());
        ConsultingProfile entity = new ConsultingProfile();
        entity.setUserId(userId);
        entity.setName(bo.getName().trim());
        entity.setSex(bo.getSex());
        entity.setAge(bo.getAge());
        entity.setPhone(bo.getPhone());
        entity.setRelation(bo.getRelation());
        iConsultingProfileService.save(entity);
        ConsultingProfileSaveVo vo = new ConsultingProfileSaveVo();
        vo.setId(entity.getId());
        return vo;
    }

    @Override
    public void update(ConsultingProfileUpdateBo bo, Long userId) {
        if (bo.getId() == null) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        ConsultingProfile existing = requireOwnedProfile(bo.getId(), userId);
        if (StringUtils.isNotBlank(bo.getName())) {
            existing.setName(bo.getName().trim());
        }
        if (bo.getSex() != null) {
            existing.setSex(bo.getSex());
        }
        if (bo.getAge() != null) {
            existing.setAge(bo.getAge());
        }
        if (bo.getPhone() != null) {
            existing.setPhone(bo.getPhone());
        }
        if (bo.getRelation() != null) {
            existing.setRelation(bo.getRelation());
        }
        validateSaveRequired(existing.getName(), existing.getSex(), existing.getAge());
        iConsultingProfileService.updateById(existing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(ConsultingProfileDeleteBo bo, Long userId) {
        List<Long> targetIds = resolveDeleteIds(bo);
        for (Long id : targetIds) {
            requireOwnedProfile(id, userId);
        }
        iConsultingProfileService.removeByIds(targetIds);
    }

    @Override
    public ConsultingProfileVo info(ConsultingProfileInfoBo bo, Long userId) {
        if (bo.getId() == null) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        ConsultingProfile entity = requireOwnedProfile(bo.getId(), userId);
        return toVo(entity);
    }

    private ConsultingProfile requireOwnedProfile(Long profileId, Long userId) {
        ConsultingProfile entity = iConsultingProfileService.getById(profileId);
        if (entity == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (!Objects.equals(entity.getUserId(), userId)) {
            throw new BizException(SystemErrorCode.FORBIDDEN);
        }
        return entity;
    }

    private void validateSaveRequired(String name, Integer sex, Integer age) {
        if (StringUtils.isBlank(name)) {
            throw new BizException("请填写当事人姓名");
        }
        if (sex == null || (sex != 1 && sex != 2)) {
            throw new BizException("请选择性别");
        }
        if (age == null || age < 1 || age > 120) {
            throw new BizException("请填写有效年龄");
        }
    }

    private List<Long> resolveDeleteIds(ConsultingProfileDeleteBo bo) {
        if (bo.getIds() != null && !bo.getIds().isEmpty()) {
            return bo.getIds();
        }
        if (bo.getId() != null) {
            return Collections.singletonList(bo.getId());
        }
        throw new BizException(AppError.VALIDATE_FAILED);
    }

    private ConsultingProfileVo toVo(ConsultingProfile entity) {
        ConsultingProfileVo vo = new ConsultingProfileVo();
        vo.setId(entity.getId());
        vo.setName(entity.getName());
        vo.setSex(entity.getSex());
        vo.setAge(entity.getAge());
        vo.setPhone(entity.getPhone());
        vo.setRelation(entity.getRelation());
        return vo;
    }
}
