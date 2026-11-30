package com.sqx.app.consulting.prescription.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.consulting.consultingProfile.db.service.IConsultingProfileService;
import com.sqx.app.consulting.consultingProfile.domain.entity.ConsultingProfile;
import com.sqx.app.consulting.indent.db.service.IIndentService;
import com.sqx.app.consulting.indent.domain.entity.Indent;
import com.sqx.app.consulting.prescription.db.service.IPrescriptionService;
import com.sqx.app.consulting.prescription.domain.bo.PrescriptionAdminInfoBo;
import com.sqx.app.consulting.prescription.domain.bo.PrescriptionAdminPageBo;
import com.sqx.app.consulting.prescription.domain.entity.Prescription;
import com.sqx.app.consulting.prescription.domain.vo.PrescriptionAdminVo;
import com.sqx.app.consulting.prescription.service.PrescriptionAdminService;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 管理端处方追溯服务实现
 */
@Service
public class PrescriptionAdminServiceImpl implements PrescriptionAdminService {

    @Resource
    private IPrescriptionService iPrescriptionService;
    @Resource
    private IIndentService iIndentService;
    @Resource
    private IPractitionerService iPractitionerService;
    @Resource
    private IConsultingProfileService iConsultingProfileService;

    @Override
    public IPage<PrescriptionAdminVo> page(PrescriptionAdminPageBo bo) {
        Page<Prescription> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<Prescription> wrapper = new LambdaQueryWrapper<>();
        if (bo.getOrderId() != null) {
            wrapper.eq(Prescription::getOrderId, bo.getOrderId());
        }
        if (bo.getPractitionerId() != null) {
            wrapper.eq(Prescription::getPractitionerId, bo.getPractitionerId());
        }
        if (StringUtils.isNotBlank(bo.getKeyword())) {
            wrapper.like(Prescription::getDiagnosis, bo.getKeyword().trim());
        }
        wrapper.orderByDesc(Prescription::getCreateTime);

        IPage<Prescription> entityPage = iPrescriptionService.page(page, wrapper);
        return PageUtil.copyPage(entityPage, assembleVoList(entityPage.getRecords()));
    }

    @Override
    public PrescriptionAdminVo info(PrescriptionAdminInfoBo bo) {
        Prescription prescription = requirePrescription(bo.getId());
        List<PrescriptionAdminVo> voList = assembleVoList(Collections.singletonList(prescription));
        return voList.isEmpty() ? null : voList.get(0);
    }

    private List<PrescriptionAdminVo> assembleVoList(List<Prescription> records) {
        if (CollectionUtils.isEmpty(records)) {
            return Collections.emptyList();
        }
        List<Long> orderIds = records.stream().map(Prescription::getOrderId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<Long> practitionerIds = records.stream().map(Prescription::getPractitionerId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());

        Map<Long, Indent> indentMap = orderIds.isEmpty() ? Collections.emptyMap()
                : iIndentService.listByIds(orderIds).stream()
                .collect(Collectors.toMap(Indent::getId, i -> i, (a, b) -> a));
        Map<Long, Practitioner> practitionerMap = practitionerIds.isEmpty() ? Collections.emptyMap()
                : iPractitionerService.listByIds(practitionerIds).stream()
                .collect(Collectors.toMap(Practitioner::getId, p -> p, (a, b) -> a));

        List<Long> profileIds = indentMap.values().stream().map(Indent::getProfileId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, ConsultingProfile> profileMap = profileIds.isEmpty() ? Collections.emptyMap()
                : iConsultingProfileService.listByIds(profileIds).stream()
                .collect(Collectors.toMap(ConsultingProfile::getId, p -> p, (a, b) -> a));

        List<PrescriptionAdminVo> result = new ArrayList<>(records.size());
        for (Prescription prescription : records) {
            Indent indent = indentMap.get(prescription.getOrderId());
            Practitioner practitioner = practitionerMap.get(prescription.getPractitionerId());
            ConsultingProfile profile = indent != null ? profileMap.get(indent.getProfileId()) : null;
            result.add(toVo(prescription, indent, practitioner, profile));
        }
        return result;
    }

    private PrescriptionAdminVo toVo(Prescription prescription, Indent indent,
                                     Practitioner practitioner, ConsultingProfile profile) {
        PrescriptionAdminVo vo = new PrescriptionAdminVo();
        vo.setId(prescription.getId());
        vo.setOrderId(prescription.getOrderId());
        vo.setPractitionerId(prescription.getPractitionerId());
        vo.setDiagnosis(prescription.getDiagnosis());
        vo.setMedicinesJson(prescription.getMedicinesJson());
        vo.setCreateTime(prescription.getCreateTime());
        if (indent != null) {
            vo.setOrderNo(indent.getOrderNo());
        }
        if (practitioner != null) {
            vo.setPractitionerName(practitioner.getName());
        }
        if (profile != null) {
            vo.setPatientName(profile.getName());
        }
        return vo;
    }

    private Prescription requirePrescription(Long id) {
        Prescription prescription = iPrescriptionService.getById(id);
        if (prescription == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return prescription;
    }
}
