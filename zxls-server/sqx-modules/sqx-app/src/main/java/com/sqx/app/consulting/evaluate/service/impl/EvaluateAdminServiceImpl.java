package com.sqx.app.consulting.evaluate.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.consulting.evaluate.db.service.IEvaluateService;
import com.sqx.app.consulting.evaluate.domain.bo.EvaluateAdminInfoBo;
import com.sqx.app.consulting.evaluate.domain.bo.EvaluateAdminPageBo;
import com.sqx.app.consulting.evaluate.domain.bo.EvaluateAdminVisibleBo;
import com.sqx.app.consulting.evaluate.domain.entity.Evaluate;
import com.sqx.app.consulting.evaluate.domain.vo.EvaluateAdminVo;
import com.sqx.app.consulting.evaluate.service.EvaluateAdminService;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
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
 * 管理端评价服务实现
 */
@Service
public class EvaluateAdminServiceImpl implements EvaluateAdminService {

    @Resource
    private IEvaluateService iEvaluateService;
    @Resource
    private IUserService iUserService;
    @Resource
    private IPractitionerService iPractitionerService;

    @Override
    public IPage<EvaluateAdminVo> page(EvaluateAdminPageBo bo) {
        Page<Evaluate> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<Evaluate> wrapper = new LambdaQueryWrapper<>();
        if (bo.getPractitionerId() != null) {
            wrapper.eq(Evaluate::getPractitionerId, bo.getPractitionerId());
        }
        if (bo.getUserId() != null) {
            wrapper.eq(Evaluate::getUserId, bo.getUserId());
        }
        if (bo.getVisible() != null) {
            wrapper.eq(Evaluate::getVisible, bo.getVisible());
        }
        if (StringUtils.isNotBlank(bo.getKeyword())) {
            wrapper.like(Evaluate::getContent, bo.getKeyword().trim());
        }
        wrapper.orderByDesc(Evaluate::getCreateTime);

        IPage<Evaluate> entityPage = iEvaluateService.page(page, wrapper);
        return PageUtil.copyPage(entityPage, assembleVoList(entityPage.getRecords()));
    }

    @Override
    public EvaluateAdminVo info(EvaluateAdminInfoBo bo) {
        Evaluate evaluate = requireEvaluate(bo.getId());
        List<EvaluateAdminVo> voList = assembleVoList(Collections.singletonList(evaluate));
        return voList.isEmpty() ? null : voList.get(0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateVisible(EvaluateAdminVisibleBo bo) {
        requireEvaluate(bo.getId());
        if (bo.getVisible() != 0 && bo.getVisible() != 1) {
            throw new BizException("可见状态无效");
        }
        Evaluate update = new Evaluate();
        update.setId(bo.getId());
        update.setVisible(bo.getVisible());
        iEvaluateService.updateById(update);
    }

    private List<EvaluateAdminVo> assembleVoList(List<Evaluate> records) {
        if (CollectionUtils.isEmpty(records)) {
            return Collections.emptyList();
        }
        Map<Long, UserEntity> userMap = loadUserMap(records);
        Map<Long, Practitioner> practitionerMap = loadPractitionerMap(records);
        List<EvaluateAdminVo> result = new ArrayList<>(records.size());
        for (Evaluate evaluate : records) {
            result.add(toVo(evaluate, userMap.get(evaluate.getUserId()),
                    practitionerMap.get(evaluate.getPractitionerId())));
        }
        return result;
    }

    private EvaluateAdminVo toVo(Evaluate evaluate, UserEntity user, Practitioner practitioner) {
        EvaluateAdminVo vo = new EvaluateAdminVo();
        vo.setId(evaluate.getId());
        vo.setOrderId(evaluate.getOrderId());
        vo.setUserId(evaluate.getUserId());
        vo.setPractitionerId(evaluate.getPractitionerId());
        vo.setStar(evaluate.getStar());
        vo.setTags(evaluate.getTags());
        vo.setContent(evaluate.getContent());
        vo.setConsultType(evaluate.getConsultType());
        vo.setVisible(evaluate.getVisible());
        vo.setCreateTime(evaluate.getCreateTime());
        if (user != null) {
            vo.setUserName(StringUtils.defaultIfBlank(user.getUserName(), user.getPhone()));
        }
        if (practitioner != null) {
            vo.setPractitionerName(practitioner.getName());
        }
        return vo;
    }

    private Map<Long, UserEntity> loadUserMap(List<Evaluate> records) {
        List<Long> userIds = records.stream().map(Evaluate::getUserId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return iUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u, (a, b) -> a));
    }

    private Map<Long, Practitioner> loadPractitionerMap(List<Evaluate> records) {
        List<Long> practitionerIds = records.stream().map(Evaluate::getPractitionerId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (practitionerIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return iPractitionerService.listByIds(practitionerIds).stream()
                .collect(Collectors.toMap(Practitioner::getId, p -> p, (a, b) -> a));
    }

    private Evaluate requireEvaluate(Long id) {
        Evaluate evaluate = iEvaluateService.getById(id);
        if (evaluate == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return evaluate;
    }
}
