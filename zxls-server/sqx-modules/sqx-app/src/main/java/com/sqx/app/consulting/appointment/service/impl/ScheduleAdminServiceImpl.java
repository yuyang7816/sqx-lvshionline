package com.sqx.app.consulting.appointment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.consulting.appointment.db.service.IPractitionerScheduleConfigService;
import com.sqx.app.consulting.appointment.domain.bo.ScheduleConfigInfoBo;
import com.sqx.app.consulting.appointment.domain.bo.ScheduleConfigPageBo;
import com.sqx.app.consulting.appointment.domain.bo.ScheduleConfigSaveBo;
import com.sqx.app.consulting.appointment.domain.bo.ScheduleRestDayBo;
import com.sqx.app.consulting.appointment.domain.entity.PractitionerScheduleConfig;
import com.sqx.app.consulting.appointment.domain.vo.ScheduleConfigListVo;
import com.sqx.app.consulting.appointment.domain.vo.ScheduleConfigVo;
import com.sqx.app.consulting.appointment.domain.vo.ScheduleRestDayVo;
import com.sqx.app.consulting.appointment.service.ScheduleAdminService;
import com.sqx.app.consulting.appointment.support.ScheduleConfigSupport;
import com.sqx.app.consulting.common.enums.AuditStatus;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 管理端排班配置服务实现（§6）
 */
@Service
public class ScheduleAdminServiceImpl implements ScheduleAdminService {

    @Resource
    private IPractitionerService iPractitionerService;
    @Resource
    private IPractitionerScheduleConfigService iPractitionerScheduleConfigService;

    @Override
    public IPage<ScheduleConfigListVo> page(ScheduleConfigPageBo bo) {
        Page<Practitioner> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<Practitioner> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Practitioner::getAuditStatus, AuditStatus.APPROVED.getCode());
        if (StringUtils.isNotBlank(bo.getKeyword())) {
            String keyword = bo.getKeyword().trim();
            wrapper.and(w -> w.like(Practitioner::getName, keyword).or().like(Practitioner::getPhone, keyword));
        }
        wrapper.orderByDesc(Practitioner::getUpdateTime);

        IPage<Practitioner> entityPage = iPractitionerService.page(page, wrapper);
        List<ScheduleConfigListVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(entityPage.getRecords())) {
            Map<Long, PractitionerScheduleConfig> configMap = loadConfigMap(entityPage.getRecords());
            for (Practitioner practitioner : entityPage.getRecords()) {
                voList.add(toListVo(practitioner, configMap.get(practitioner.getId())));
            }
        }
        return PageUtil.copyPage(entityPage, voList);
    }

    @Override
    public ScheduleConfigVo info(ScheduleConfigInfoBo bo) {
        Practitioner practitioner = requireApprovedPractitioner(bo.getPractitionerId());
        PractitionerScheduleConfig config = iPractitionerScheduleConfigService.getByPractitionerId(practitioner.getId());
        return toDetailVo(practitioner, config);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(ScheduleConfigSaveBo bo) {
        Practitioner practitioner = requireApprovedPractitioner(bo.getPractitionerId());
        LocalTime workStart = parseWorkTime(bo.getWorkStart(), "工作开始时间");
        LocalTime workEnd = parseWorkTime(bo.getWorkEnd(), "工作结束时间");
        if (!workEnd.isAfter(workStart)) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        int slotMinutes = bo.getSlotMinutes();
        if (slotMinutes != 15 && slotMinutes != 30 && slotMinutes != 60) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }

        List<ScheduleRestDayBo> restDays = ScheduleConfigSupport.sanitizeRestDays(bo.getRestDays());
        int status = bo.getStatus() == null ? ScheduleConfigSupport.STATUS_CUSTOM : bo.getStatus();

        PractitionerScheduleConfig existing = iPractitionerScheduleConfigService.getByPractitionerId(practitioner.getId());
        PractitionerScheduleConfig config = existing == null ? new PractitionerScheduleConfig() : existing;
        config.setPractitionerId(practitioner.getId());
        config.setWorkStart(workStart);
        config.setWorkEnd(workEnd);
        config.setSlotMinutes(slotMinutes);
        config.setStatus(status);
        config.setRestSlotsJson(ScheduleConfigSupport.serializeRestDays(restDays));

        if (existing == null) {
            iPractitionerScheduleConfigService.save(config);
        } else {
            iPractitionerScheduleConfigService.updateById(config);
        }
    }

    private Map<Long, PractitionerScheduleConfig> loadConfigMap(List<Practitioner> practitioners) {
        List<Long> ids = practitioners.stream().map(Practitioner::getId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(ids)) {
            return Collections.emptyMap();
        }
        List<PractitionerScheduleConfig> configs = iPractitionerScheduleConfigService.list(
                new LambdaQueryWrapper<PractitionerScheduleConfig>()
                        .in(PractitionerScheduleConfig::getPractitionerId, ids));
        return configs.stream().collect(Collectors.toMap(
                PractitionerScheduleConfig::getPractitionerId, Function.identity(), (a, b) -> a));
    }

    private ScheduleConfigListVo toListVo(Practitioner practitioner, PractitionerScheduleConfig config) {
        ScheduleConfigListVo vo = new ScheduleConfigListVo();
        vo.setPractitionerId(practitioner.getId());
        vo.setPractitionerName(practitioner.getName());
        vo.setPractitionerPhone(practitioner.getPhone());
        vo.setConfigured(config != null);
        if (config != null && ScheduleConfigSupport.isCustomEnabled(config)) {
            vo.setWorkStart(ScheduleConfigSupport.formatTime(config.getWorkStart()));
            vo.setWorkEnd(ScheduleConfigSupport.formatTime(config.getWorkEnd()));
            vo.setSlotMinutes(config.getSlotMinutes());
            vo.setStatus(config.getStatus());
            vo.setRestDayCount(ScheduleConfigSupport.countRestDays(config.getRestSlotsJson()));
        } else {
            vo.setWorkStart(ScheduleConfigSupport.formatTime(ScheduleConfigSupport.DEFAULT_WORK_START));
            vo.setWorkEnd(ScheduleConfigSupport.formatTime(ScheduleConfigSupport.DEFAULT_WORK_END));
            vo.setSlotMinutes(ScheduleConfigSupport.DEFAULT_SLOT_MINUTES);
            vo.setStatus(ScheduleConfigSupport.STATUS_DEFAULT);
            vo.setRestDayCount(0);
        }
        return vo;
    }

    private ScheduleConfigVo toDetailVo(Practitioner practitioner, PractitionerScheduleConfig config) {
        ScheduleConfigVo vo = new ScheduleConfigVo();
        vo.setPractitionerId(practitioner.getId());
        vo.setPractitionerName(practitioner.getName());
        vo.setPractitionerPhone(practitioner.getPhone());
        if (config != null) {
            vo.setId(config.getId());
            vo.setWorkStart(ScheduleConfigSupport.formatTime(config.getWorkStart()));
            vo.setWorkEnd(ScheduleConfigSupport.formatTime(config.getWorkEnd()));
            vo.setSlotMinutes(config.getSlotMinutes());
            vo.setStatus(config.getStatus());
            List<ScheduleRestDayVo> restDays = ScheduleConfigSupport.parseRestDays(config.getRestSlotsJson());
            vo.setRestDays(restDays);
        } else {
            vo.setWorkStart(ScheduleConfigSupport.formatTime(ScheduleConfigSupport.DEFAULT_WORK_START));
            vo.setWorkEnd(ScheduleConfigSupport.formatTime(ScheduleConfigSupport.DEFAULT_WORK_END));
            vo.setSlotMinutes(ScheduleConfigSupport.DEFAULT_SLOT_MINUTES);
            vo.setStatus(ScheduleConfigSupport.STATUS_DEFAULT);
            vo.setRestDays(Collections.emptyList());
        }
        return vo;
    }

    private Practitioner requireApprovedPractitioner(Long practitionerId) {
        if (practitionerId == null) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        Practitioner practitioner = iPractitionerService.getById(practitionerId);
        if (practitioner == null || !Objects.equals(AuditStatus.APPROVED.getCode(), practitioner.getAuditStatus())) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return practitioner;
    }

    private LocalTime parseWorkTime(String text, String fieldName) {
        if (StringUtils.isBlank(text)) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        try {
            return ScheduleConfigSupport.parseTime(text);
        } catch (Exception ex) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
    }
}
