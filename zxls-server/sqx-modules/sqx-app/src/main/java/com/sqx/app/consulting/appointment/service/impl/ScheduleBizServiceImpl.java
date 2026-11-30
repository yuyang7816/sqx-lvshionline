package com.sqx.app.consulting.appointment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.consulting.appointment.db.service.IPractitionerScheduleConfigService;
import com.sqx.app.consulting.appointment.db.service.IScheduleSlotService;
import com.sqx.app.consulting.appointment.domain.bo.ScheduleAvailableBo;
import com.sqx.app.consulting.appointment.domain.entity.PractitionerScheduleConfig;
import com.sqx.app.consulting.appointment.domain.entity.ScheduleSlot;
import com.sqx.app.consulting.appointment.domain.vo.ScheduleDayVo;
import com.sqx.app.consulting.appointment.service.ScheduleBizService;
import com.sqx.app.consulting.appointment.support.ScheduleConfigSupport;
import com.sqx.app.consulting.appointment.support.ScheduleSlotGenerator;
import com.sqx.app.consulting.common.enums.AuditStatus;
import com.sqx.app.consulting.common.enums.OrderStatus;
import com.sqx.app.consulting.common.validator.ConsultingEnumValidator;
import com.sqx.app.consulting.indent.db.service.IIndentService;
import com.sqx.app.consulting.indent.domain.entity.Indent;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import com.sqx.common.core.exception.BizException;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 可约时段业务实现（§4.8.1）
 */
@Service
public class ScheduleBizServiceImpl implements ScheduleBizService {

    private static final List<Integer> ACTIVE_ORDER_STATUSES = Arrays.asList(
            OrderStatus.UNPAID.getCode(),
            OrderStatus.PENDING_CONSULT.getCode(),
            OrderStatus.CONSULTING.getCode()
    );

    @Resource
    private IPractitionerService iPractitionerService;
    @Resource
    private IScheduleSlotService iScheduleSlotService;
    @Resource
    private IIndentService iIndentService;
    @Resource
    private IPractitionerScheduleConfigService iPractitionerScheduleConfigService;

    @Override
    public List<ScheduleDayVo> available(ScheduleAvailableBo bo) {
        if (bo.getPractitionerId() == null) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        if (bo.getConsultType() != null && !ConsultingEnumValidator.isValidConsultType(bo.getConsultType())) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        Practitioner practitioner = iPractitionerService.getById(bo.getPractitionerId());
        if (practitioner == null || !AuditStatus.APPROVED.getCode().equals(practitioner.getAuditStatus())) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }

        List<LocalDate> targetDates = ScheduleSlotGenerator.resolveDates(
                bo.getDates(), bo.getStartDate(), bo.getEndDate(), bo.getDays());
        if (targetDates.isEmpty()) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }

        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();
        LocalDate rangeStart = targetDates.get(0);
        LocalDate rangeEnd = targetDates.get(targetDates.size() - 1);
        LocalDateTime rangeStartTime = rangeStart.atStartOfDay();
        LocalDateTime rangeEndTime = rangeEnd.plusDays(1).atStartOfDay();

        Set<LocalDateTime> occupiedStarts = loadOccupiedStarts(
                bo.getPractitionerId(), rangeStartTime, rangeEndTime);

        PractitionerScheduleConfig scheduleConfig =
                iPractitionerScheduleConfigService.getByPractitionerId(bo.getPractitionerId());
        occupiedStarts.addAll(ScheduleConfigSupport.loadRestStarts(
                scheduleConfig, rangeStartTime, rangeEndTime));

        return targetDates.stream()
                .map(date -> ScheduleSlotGenerator.buildDayVo(date, today, now, occupiedStarts, scheduleConfig))
                .collect(Collectors.toList());
    }

    /**
     * 加载已被预约/锁定的时段起点
     */
    @Override
    public Set<LocalDateTime> loadOccupiedStarts(Long practitionerId, LocalDateTime rangeStart, LocalDateTime rangeEnd) {
        Set<LocalDateTime> occupied = new HashSet<>();

        List<ScheduleSlot> lockedSlots = iScheduleSlotService.list(new LambdaQueryWrapper<ScheduleSlot>()
                .eq(ScheduleSlot::getPractitionerId, practitionerId)
                .ge(ScheduleSlot::getStartTime, rangeStart)
                .lt(ScheduleSlot::getStartTime, rangeEnd)
                .isNotNull(ScheduleSlot::getLockedOrderId));
        for (ScheduleSlot slot : lockedSlots) {
            occupied.add(normalize(slot.getStartTime()));
        }

        List<Indent> activeOrders = iIndentService.list(new LambdaQueryWrapper<Indent>()
                .eq(Indent::getPractitionerId, practitionerId)
                .in(Indent::getOrderStatus, ACTIVE_ORDER_STATUSES)
                .isNotNull(Indent::getAppointTime)
                .ge(Indent::getAppointTime, rangeStart)
                .lt(Indent::getAppointTime, rangeEnd));
        for (Indent indent : activeOrders) {
            occupied.add(normalize(indent.getAppointTime()));
        }

        PractitionerScheduleConfig scheduleConfig = iPractitionerScheduleConfigService.getByPractitionerId(practitionerId);
        occupied.addAll(ScheduleConfigSupport.loadRestStarts(scheduleConfig, rangeStart, rangeEnd));
        return occupied;
    }

    private LocalDateTime normalize(LocalDateTime dateTime) {
        LocalDateTime normalized = ScheduleSlotGenerator.normalizeSlotStart(dateTime);
        return normalized == null ? null : normalized.withSecond(0).withNano(0);
    }
}
