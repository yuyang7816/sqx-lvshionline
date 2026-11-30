package com.sqx.app.consulting.appointment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.consulting.appointment.db.service.IAppointmentChangeLogService;
import com.sqx.app.consulting.appointment.db.service.IScheduleSlotService;
import com.sqx.app.consulting.appointment.domain.bo.AppointmentAdminChangeTimeBo;
import com.sqx.app.consulting.appointment.domain.bo.AppointmentAdminPageBo;
import com.sqx.app.consulting.appointment.domain.bo.AppointmentChangeLogPageBo;
import com.sqx.app.consulting.appointment.domain.entity.AppointmentChangeLog;
import com.sqx.app.consulting.appointment.domain.entity.ScheduleSlot;
import com.sqx.app.consulting.appointment.domain.vo.AppointmentAdminVo;
import com.sqx.app.consulting.appointment.domain.vo.AppointmentChangeLogVo;
import com.sqx.app.consulting.appointment.service.AppointmentAdminService;
import com.sqx.app.consulting.appointment.service.ScheduleBizService;
import com.sqx.app.consulting.appointment.support.ConsultingNotifyService;
import com.sqx.app.consulting.appointment.support.ScheduleSlotGenerator;
import com.sqx.app.consulting.common.enums.ConsultingBizError;
import com.sqx.app.consulting.common.enums.OrderStatus;
import com.sqx.app.consulting.indent.db.service.IIndentService;
import com.sqx.app.consulting.indent.domain.entity.Indent;
import com.sqx.app.consulting.indent.support.IndentOrderSupport;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 管理端预约总览服务实现
 */
@Service
public class AppointmentAdminServiceImpl implements AppointmentAdminService {

    private static final DateTimeFormatter APPOINT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String OPERATOR_TYPE_ADMIN = "admin";

    @Resource
    private IIndentService iIndentService;
    @Resource
    private IUserService iUserService;
    @Resource
    private IPractitionerService iPractitionerService;
    @Resource
    private IAppointmentChangeLogService iAppointmentChangeLogService;
    @Resource
    private IScheduleSlotService iScheduleSlotService;
    @Resource
    private ScheduleBizService scheduleBizService;
    @Resource
    private ConsultingNotifyService consultingNotifyService;

    @Override
    public IPage<AppointmentAdminVo> page(AppointmentAdminPageBo bo) {
        Page<Indent> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<Indent> wrapper = new LambdaQueryWrapper<>();
        if (bo.getPractitionerId() != null) {
            wrapper.eq(Indent::getPractitionerId, bo.getPractitionerId());
        }
        if (bo.getOrderStatus() != null) {
            wrapper.eq(Indent::getOrderStatus, bo.getOrderStatus());
        }
        applyKeywordFilter(wrapper, bo.getKeyword());
        applyAppointTimeRange(wrapper, bo.getAppointTimeStart(), bo.getAppointTimeEnd());
        // 有预约时间按预约时间排，图文等无预约时间的按创建时间
        wrapper.last("ORDER BY IFNULL(appoint_time, create_time) ASC");

        IPage<Indent> entityPage = iIndentService.page(page, wrapper);
        return PageUtil.copyPage(entityPage, assembleVoList(entityPage.getRecords()));
    }

    /**
     * 日期范围：有 appoint_time 用预约时间；为空则回退 create_time（图文单）
     */
    private void applyAppointTimeRange(LambdaQueryWrapper<Indent> wrapper,
                                       LocalDateTime start, LocalDateTime end) {
        if (start == null && end == null) {
            return;
        }
        wrapper.and(w -> w
                .and(a -> {
                    a.isNotNull(Indent::getAppointTime);
                    if (start != null) {
                        a.ge(Indent::getAppointTime, start);
                    }
                    if (end != null) {
                        a.le(Indent::getAppointTime, end);
                    }
                })
                .or(b -> {
                    b.isNull(Indent::getAppointTime);
                    if (start != null) {
                        b.ge(Indent::getCreateTime, start);
                    }
                    if (end != null) {
                        b.le(Indent::getCreateTime, end);
                    }
                }));
    }

    private void applyKeywordFilter(LambdaQueryWrapper<Indent> wrapper, String keyword) {
        if (StringUtils.isBlank(keyword)) {
            return;
        }
        String trimmed = keyword.trim();
        List<Long> practitionerIds = iPractitionerService.list(new LambdaQueryWrapper<Practitioner>()
                        .and(p -> p.like(Practitioner::getName, trimmed).or().like(Practitioner::getPhone, trimmed)))
                .stream()
                .map(Practitioner::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        List<Long> userIds = iUserService.list(new LambdaQueryWrapper<UserEntity>()
                        .and(u -> u.like(UserEntity::getPhone, trimmed).or().like(UserEntity::getUserName, trimmed)))
                .stream()
                .map(UserEntity::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        wrapper.and(w -> {
            w.like(Indent::getOrderNo, trimmed);
            if (CollectionUtils.isNotEmpty(practitionerIds)) {
                w.or().in(Indent::getPractitionerId, practitionerIds);
            }
            if (CollectionUtils.isNotEmpty(userIds)) {
                w.or().in(Indent::getUserId, userIds);
            }
        });
    }

    @Override
    public IPage<AppointmentChangeLogVo> changeLogPage(AppointmentChangeLogPageBo bo) {
        try {
            Page<AppointmentChangeLog> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
            LambdaQueryWrapper<AppointmentChangeLog> wrapper = new LambdaQueryWrapper<>();
            Long orderId = bo.getOrderId();
            if (orderId == null && StringUtils.isNotBlank(bo.getOrderNo())) {
                Indent indent = iIndentService.getOne(new LambdaQueryWrapper<Indent>()
                        .eq(Indent::getOrderNo, bo.getOrderNo().trim())
                        .last("LIMIT 1"));
                if (indent == null) {
                    return PageUtil.copyPage(page, Collections.emptyList());
                }
                orderId = indent.getId();
            }
            if (orderId != null) {
                wrapper.eq(AppointmentChangeLog::getOrderId, orderId);
            }
            if (bo.getPractitionerId() != null) {
                wrapper.eq(AppointmentChangeLog::getPractitionerId, bo.getPractitionerId());
            }
            Long userId = bo.getUserId();
            if (userId == null && StringUtils.isNotBlank(bo.getPhone())) {
                UserEntity user = iUserService.getOne(new LambdaQueryWrapper<UserEntity>()
                        .eq(UserEntity::getPhone, bo.getPhone().trim())
                        .last("LIMIT 1"));
                if (user == null) {
                    return PageUtil.copyPage(page, Collections.emptyList());
                }
                userId = user.getUserId();
            }
            if (userId != null) {
                wrapper.eq(AppointmentChangeLog::getUserId, userId);
            }
            if (StringUtils.isNotBlank(bo.getOperatorType())) {
                wrapper.eq(AppointmentChangeLog::getOperatorType, bo.getOperatorType().trim());
            }
            wrapper.orderByDesc(AppointmentChangeLog::getCreateTime);

            IPage<AppointmentChangeLog> entityPage = iAppointmentChangeLogService.page(page, wrapper);
            return PageUtil.copyPage(entityPage, assembleChangeLogVoList(entityPage.getRecords()));
        } catch (Exception e) {
            throw new BizException("改约记录查询失败，请确认已执行库表迁移（appointment_change_log）");
        }
    }

    private List<AppointmentChangeLogVo> assembleChangeLogVoList(List<AppointmentChangeLog> logs) {
        if (CollectionUtils.isEmpty(logs)) {
            return Collections.emptyList();
        }
        List<Long> orderIds = logs.stream().map(AppointmentChangeLog::getOrderId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<Long> userIds = new ArrayList<>(logs.stream().map(AppointmentChangeLog::getUserId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList()));
        List<Long> practitionerIds = new ArrayList<>(logs.stream().map(AppointmentChangeLog::getPractitionerId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList()));

        Map<Long, Indent> indentMap = orderIds.isEmpty() ? Collections.emptyMap()
                : iIndentService.listByIds(orderIds).stream()
                .collect(Collectors.toMap(Indent::getId, i -> i, (a, b) -> a));
        for (Indent indent : indentMap.values()) {
            if (indent.getUserId() != null) {
                userIds.add(indent.getUserId());
            }
            if (indent.getPractitionerId() != null) {
                practitionerIds.add(indent.getPractitionerId());
            }
        }
        userIds = userIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        practitionerIds = practitionerIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());

        Map<Long, UserEntity> userMap = userIds.isEmpty() ? Collections.emptyMap()
                : iUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u, (a, b) -> a));
        Map<Long, Practitioner> practitionerMap = practitionerIds.isEmpty() ? Collections.emptyMap()
                : iPractitionerService.listByIds(practitionerIds).stream()
                .collect(Collectors.toMap(Practitioner::getId, p -> p, (a, b) -> a));

        List<AppointmentChangeLogVo> result = new ArrayList<>(logs.size());
        for (AppointmentChangeLog log : logs) {
            AppointmentChangeLogVo vo = new AppointmentChangeLogVo();
            BeanUtils.copyProperties(log, vo);
            Indent indent = indentMap.get(log.getOrderId());
            if (indent != null) {
                vo.setOrderNo(indent.getOrderNo());
                if (vo.getUserId() == null) {
                    vo.setUserId(indent.getUserId());
                }
                if (vo.getPractitionerId() == null) {
                    vo.setPractitionerId(indent.getPractitionerId());
                }
            }
            UserEntity user = userMap.get(vo.getUserId());
            if (user != null) {
                vo.setUserName(StringUtils.defaultIfBlank(user.getUserName(), "-"));
                vo.setUserPhone(user.getPhone());
            }
            Practitioner practitioner = practitionerMap.get(vo.getPractitionerId());
            if (practitioner != null) {
                vo.setPractitionerName(practitioner.getName());
            }
            result.add(vo);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminChangeTime(AppointmentAdminChangeTimeBo bo) {
        if (bo.getOrderId() == null || StringUtils.isBlank(bo.getAppointTime())) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }

        Indent indent = iIndentService.getById(bo.getOrderId());
        if (indent == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (!OrderStatus.PENDING_CONSULT.getCode().equals(indent.getOrderStatus())) {
            throw new BizException(ConsultingBizError.ORDER_STATUS_NOT_ALLOWED);
        }

        LocalDateTime newAppointTime = parseAppointTime(bo.getAppointTime());
        if (!newAppointTime.isAfter(LocalDateTime.now())) {
            throw new BizException(ConsultingBizError.SLOT_UNAVAILABLE);
        }

        LocalDateTime normalizedNew = ScheduleSlotGenerator.normalizeSlotStart(newAppointTime);
        LocalDateTime oldAppointTime = indent.getAppointTime() == null
                ? null
                : ScheduleSlotGenerator.normalizeSlotStart(indent.getAppointTime());

        if (Objects.equals(normalizedNew, oldAppointTime)) {
            return;
        }

        Long practitionerId = indent.getPractitionerId();
        Set<LocalDateTime> occupied = scheduleBizService.loadOccupiedStarts(
                practitionerId,
                normalizedNew.toLocalDate().atStartOfDay(),
                normalizedNew.toLocalDate().plusDays(1).atStartOfDay());
        occupied.remove(oldAppointTime);
        if (occupied.contains(normalizedNew)) {
            throw new BizException(ConsultingBizError.SLOT_UNAVAILABLE);
        }

        releaseSlot(practitionerId, oldAppointTime, indent.getId());
        lockSlot(practitionerId, normalizedNew, indent.getId());

        Indent update = new Indent();
        update.setId(indent.getId());
        update.setAppointTime(normalizedNew);
        iIndentService.updateById(update);

        saveChangeLog(indent, oldAppointTime, normalizedNew, bo.getOperatorUserId(), bo.getRemark());

        Practitioner practitioner = practitionerId == null ? null : iPractitionerService.getById(practitionerId);
        String practitionerName = practitioner == null ? "" : practitioner.getName();
        consultingNotifyService.notifyAppointmentReschedule(
                indent.getUserId(), practitionerName, normalizedNew);
    }

    private void saveChangeLog(Indent indent, LocalDateTime oldAppointTime, LocalDateTime newAppointTime,
                               Long operatorUserId, String remark) {
        AppointmentChangeLog log = new AppointmentChangeLog();
        log.setOrderId(indent.getId());
        log.setPractitionerId(indent.getPractitionerId());
        log.setUserId(indent.getUserId());
        log.setOldAppointTime(oldAppointTime);
        log.setNewAppointTime(newAppointTime);
        log.setOperatorType(OPERATOR_TYPE_ADMIN);
        log.setOperatorUserId(operatorUserId);
        log.setRemark(remark);
        iAppointmentChangeLogService.save(log);
    }

    private List<AppointmentAdminVo> assembleVoList(List<Indent> indents) {
        if (CollectionUtils.isEmpty(indents)) {
            return Collections.emptyList();
        }
        List<Long> userIds = indents.stream().map(Indent::getUserId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<Long> practitionerIds = indents.stream().map(Indent::getPractitionerId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, UserEntity> userMap = userIds.isEmpty() ? Collections.emptyMap()
                : iUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u, (a, b) -> a));
        Map<Long, Practitioner> practitionerMap = practitionerIds.isEmpty() ? Collections.emptyMap()
                : iPractitionerService.listByIds(practitionerIds).stream()
                .collect(Collectors.toMap(Practitioner::getId, p -> p, (a, b) -> a));

        List<AppointmentAdminVo> result = new ArrayList<>(indents.size());
        for (Indent indent : indents) {
            AppointmentAdminVo vo = new AppointmentAdminVo();
            vo.setOrderId(indent.getId());
            vo.setOrderNo(indent.getOrderNo());
            vo.setUserId(indent.getUserId());
            vo.setPractitionerId(indent.getPractitionerId());
            // 展示用：无预约时间时回退下单时间，避免列表/日历大量空白
            vo.setAppointTime(indent.getAppointTime() != null ? indent.getAppointTime() : indent.getCreateTime());
            vo.setOrderStatus(indent.getOrderStatus());
            vo.setOrderStatusText(IndentOrderSupport.orderStatusText(indent.getOrderStatus()));
            UserEntity user = userMap.get(indent.getUserId());
            if (user != null) {
                vo.setUserName(StringUtils.defaultIfBlank(user.getUserName(), user.getPhone()));
            }
            Practitioner practitioner = practitionerMap.get(indent.getPractitionerId());
            if (practitioner != null) {
                vo.setPractitionerName(practitioner.getName());
            }
            result.add(vo);
        }
        return result;
    }

    private LocalDateTime parseAppointTime(String appointTime) {
        try {
            return LocalDateTime.parse(appointTime.trim(), APPOINT_FMT);
        } catch (DateTimeParseException ex) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
    }

    private void releaseSlot(Long practitionerId, LocalDateTime startTime, Long orderId) {
        if (startTime == null || practitionerId == null) {
            return;
        }
        ScheduleSlot slot = iScheduleSlotService.getOne(new LambdaQueryWrapper<ScheduleSlot>()
                .eq(ScheduleSlot::getPractitionerId, practitionerId)
                .eq(ScheduleSlot::getStartTime, startTime)
                .last("LIMIT 1"));
        if (slot != null && Objects.equals(slot.getLockedOrderId(), orderId)) {
            ScheduleSlot update = new ScheduleSlot();
            update.setId(slot.getId());
            update.setLockedOrderId(null);
            iScheduleSlotService.updateById(update);
        }
    }

    private void lockSlot(Long practitionerId, LocalDateTime startTime, Long orderId) {
        ScheduleSlot slot = iScheduleSlotService.getOne(new LambdaQueryWrapper<ScheduleSlot>()
                .eq(ScheduleSlot::getPractitionerId, practitionerId)
                .eq(ScheduleSlot::getStartTime, startTime)
                .last("LIMIT 1"));
        if (slot != null) {
            if (slot.getLockedOrderId() != null && !Objects.equals(slot.getLockedOrderId(), orderId)) {
                throw new BizException(ConsultingBizError.SLOT_UNAVAILABLE);
            }
            ScheduleSlot update = new ScheduleSlot();
            update.setId(slot.getId());
            update.setLockedOrderId(orderId);
            iScheduleSlotService.updateById(update);
            return;
        }
        ScheduleSlot entity = new ScheduleSlot();
        entity.setPractitionerId(practitionerId);
        entity.setStartTime(startTime);
        entity.setEndTime(startTime.plusMinutes(30));
        entity.setLockedOrderId(orderId);
        iScheduleSlotService.save(entity);
    }
}
