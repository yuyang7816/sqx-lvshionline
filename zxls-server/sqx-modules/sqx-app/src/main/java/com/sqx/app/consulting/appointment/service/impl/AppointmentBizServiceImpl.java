package com.sqx.app.consulting.appointment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.consulting.appointment.db.service.IAppointmentChangeLogService;
import com.sqx.app.consulting.appointment.db.service.IScheduleSlotService;
import com.sqx.app.consulting.appointment.domain.entity.AppointmentChangeLog;
import com.sqx.app.consulting.appointment.domain.bo.AppointmentChangeTimeBo;
import com.sqx.app.consulting.appointment.domain.bo.AppointmentDayListBo;
import com.sqx.app.consulting.appointment.domain.bo.AppointmentInfoBo;
import com.sqx.app.consulting.appointment.domain.entity.ScheduleSlot;
import com.sqx.app.consulting.appointment.domain.vo.AppointmentCardVo;
import com.sqx.app.consulting.appointment.domain.vo.AppointmentDayListVo;
import com.sqx.app.consulting.appointment.domain.vo.AppointmentDaySummaryVo;
import com.sqx.app.consulting.appointment.domain.vo.AppointmentInfoVo;
import com.sqx.app.consulting.appointment.service.AppointmentBizService;
import com.sqx.app.consulting.appointment.service.ScheduleBizService;
import com.sqx.app.consulting.appointment.support.AppointmentWorkbenchSupport;
import com.sqx.app.consulting.appointment.support.ConsultingNotifyService;
import com.sqx.app.consulting.appointment.support.ScheduleSlotGenerator;
import com.sqx.app.consulting.common.enums.AuditStatus;
import com.sqx.app.consulting.common.enums.ConsultType;
import com.sqx.app.consulting.common.enums.ConsultingBizError;
import com.sqx.app.consulting.common.enums.OrderStatus;
import com.sqx.app.consulting.consultingProfile.db.service.IConsultingProfileService;
import com.sqx.app.consulting.consultingProfile.domain.entity.ConsultingProfile;
import com.sqx.app.consulting.indent.db.service.IIndentService;
import com.sqx.app.consulting.indent.domain.entity.Indent;
import com.sqx.app.consulting.indent.support.IndentOrderSupport;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerTroubleService;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import com.sqx.app.consulting.practitioner.domain.entity.PractitionerTrouble;
import com.sqx.app.consulting.trouble.db.service.ITroubleService;
import com.sqx.app.consulting.trouble.domain.entity.Trouble;
import com.sqx.common.core.enums.SystemErrorCode;
import com.sqx.common.core.exception.BizException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 预约工作台与改期业务实现（§4.8.2 / §4.10）
 */
@Service
public class AppointmentBizServiceImpl implements AppointmentBizService {

    private static final DateTimeFormatter APPOINT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    @Resource
    private IPractitionerService iPractitionerService;
    @Resource
    private IPractitionerTroubleService iPractitionerTroubleService;
    @Resource
    private ITroubleService iTroubleService;
    @Resource
    private IIndentService iIndentService;
    @Resource
    private IScheduleSlotService iScheduleSlotService;
    @Resource
    private IConsultingProfileService iConsultingProfileService;
    @Resource
    private IUserService iUserService;
    @Resource
    private ScheduleBizService scheduleBizService;
    @Resource
    private ConsultingNotifyService consultingNotifyService;
    @Resource
    private ObjectMapper objectMapper;
    @Resource
    private IAppointmentChangeLogService iAppointmentChangeLogService;

    private static final String OPERATOR_TYPE_PRACTITIONER = "practitioner";

    @Override
    public List<AppointmentDaySummaryVo> daySummary(String startDate, Integer days, Long userId) {
        Practitioner practitioner = requireApprovedPractitioner(userId);
        int dayCount = days != null && days > 0 ? days : 2;
        List<LocalDate> dates = ScheduleSlotGenerator.resolveDates(null, startDate, null, dayCount);
        if (dates.isEmpty()) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }

        LocalDate rangeStart = dates.get(0);
        LocalDate rangeEnd = dates.get(dates.size() - 1);
        List<Indent> indents = loadWorkbenchIndents(practitioner.getId(), rangeStart, rangeEnd.plusDays(1));
        Map<Long, UserEntity> userMap = loadUserMap(indents);

        LocalDate today = LocalDate.now();
        List<AppointmentDaySummaryVo> result = new ArrayList<>(dates.size());
        for (LocalDate date : dates) {
            List<Indent> dayIndents = filterAndSortByDate(indents, date);

            AppointmentDaySummaryVo vo = new AppointmentDaySummaryVo();
            vo.setDate(date.format(DATE_FMT));
            vo.setDateLabel(ScheduleSlotGenerator.buildDateLabel(date, today));
            vo.setTitle(AppointmentWorkbenchSupport.buildSummaryTitle(date, today));
            vo.setCount(dayIndents.size());
            vo.setAvatars(collectAvatars(dayIndents, userMap));
            result.add(vo);
        }
        return result;
    }

    @Override
    public AppointmentDayListVo dayList(AppointmentDayListBo bo, Long userId) {
        Practitioner practitioner = requireApprovedPractitioner(userId);
        LocalDate date = parseDate(bo.getDate());
        List<Indent> indents = filterAndSortByDate(
                loadWorkbenchIndents(practitioner.getId(), date, date.plusDays(1)), date);
        String troubleName = loadPrimaryTroubleName(practitioner.getId());

        AppointmentDayListVo vo = new AppointmentDayListVo();
        vo.setRecords(assembleCardList(indents, troubleName));
        return vo;
    }

    @Override
    public AppointmentInfoVo info(AppointmentInfoBo bo, Long userId) {
        Practitioner practitioner = requireApprovedPractitioner(userId);
        Indent indent = iIndentService.getById(bo.getOrderId());
        if (indent == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (!Objects.equals(indent.getPractitionerId(), practitioner.getId())) {
            throw new BizException(SystemErrorCode.FORBIDDEN);
        }
        if (!AppointmentWorkbenchSupport.VISIBLE_STATUSES.contains(indent.getOrderStatus())) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        String troubleName = loadPrimaryTroubleName(practitioner.getId());
        return toInfoVo(indent, troubleName);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeTime(AppointmentChangeTimeBo bo, Long userId) {
        Practitioner practitioner = requireApprovedPractitioner(userId);
        if (bo.getOrderId() == null || StringUtils.isBlank(bo.getAppointTime())) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }

        Indent indent = iIndentService.getById(bo.getOrderId());
        if (indent == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (!Objects.equals(indent.getPractitionerId(), practitioner.getId())) {
            throw new BizException(SystemErrorCode.FORBIDDEN);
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

        Set<LocalDateTime> occupied = scheduleBizService.loadOccupiedStarts(
                practitioner.getId(),
                normalizedNew.toLocalDate().atStartOfDay(),
                normalizedNew.toLocalDate().plusDays(1).atStartOfDay());
        occupied.remove(oldAppointTime);
        if (occupied.contains(normalizedNew)) {
            throw new BizException(ConsultingBizError.SLOT_UNAVAILABLE);
        }

        releaseSlot(practitioner.getId(), oldAppointTime, indent.getId());
        lockSlot(practitioner.getId(), normalizedNew, indent.getId());

        Indent update = new Indent();
        update.setId(indent.getId());
        update.setAppointTime(normalizedNew);
        iIndentService.updateById(update);

        saveChangeLog(indent, oldAppointTime, normalizedNew, OPERATOR_TYPE_PRACTITIONER, userId, null);

        consultingNotifyService.notifyAppointmentReschedule(
                indent.getUserId(), practitioner.getName(), normalizedNew);
    }

    private void saveChangeLog(Indent indent, LocalDateTime oldAppointTime, LocalDateTime newAppointTime,
                               String operatorType, Long operatorUserId, String remark) {
        AppointmentChangeLog log = new AppointmentChangeLog();
        log.setOrderId(indent.getId());
        log.setPractitionerId(indent.getPractitionerId());
        log.setUserId(indent.getUserId());
        log.setOldAppointTime(oldAppointTime);
        log.setNewAppointTime(newAppointTime);
        log.setOperatorType(operatorType);
        log.setOperatorUserId(operatorUserId);
        log.setRemark(remark);
        iAppointmentChangeLogService.save(log);
    }

    private List<Indent> loadWorkbenchIndents(Long practitionerId, LocalDate startInclusive, LocalDate endExclusive) {
        LocalDateTime rangeStart = startInclusive.atStartOfDay();
        LocalDateTime rangeEnd = endExclusive.atStartOfDay();
        return iIndentService.list(new LambdaQueryWrapper<Indent>()
                .eq(Indent::getPractitionerId, practitionerId)
                .in(Indent::getOrderStatus, AppointmentWorkbenchSupport.VISIBLE_STATUSES)
                .and(wrapper -> wrapper
                        .ge(Indent::getAppointTime, rangeStart).lt(Indent::getAppointTime, rangeEnd)
                        .or(sub -> sub.isNull(Indent::getAppointTime)
                                .ge(Indent::getCreateTime, rangeStart)
                                .lt(Indent::getCreateTime, rangeEnd))));
    }

    private List<Indent> filterAndSortByDate(List<Indent> indents, LocalDate date) {
        return indents.stream()
                .filter(indent -> AppointmentWorkbenchSupport.isOnDate(indent, date))
                .sorted(Comparator.comparing(AppointmentWorkbenchSupport::resolveEffectiveAppointTime))
                .collect(Collectors.toList());
    }

    private List<String> collectAvatars(List<Indent> indents, Map<Long, UserEntity> userMap) {
        List<String> avatars = new ArrayList<>();
        for (Indent indent : indents) {
            UserEntity user = userMap.get(indent.getUserId());
            if (user != null && StringUtils.isNotBlank(user.getAvatar())) {
                avatars.add(user.getAvatar());
            }
        }
        return avatars;
    }

    private List<AppointmentCardVo> assembleCardList(List<Indent> indents, String troubleName) {
        if (indents == null || indents.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, ConsultingProfile> profileMap = loadProfileMap(indents);
        Map<Long, UserEntity> userMap = loadUserMap(indents);
        LocalDateTime now = LocalDateTime.now();
        List<AppointmentCardVo> result = new ArrayList<>(indents.size());
        for (Indent indent : indents) {
            result.add(toCardVo(indent,
                    profileMap.get(indent.getProfileId()),
                    userMap.get(indent.getUserId()),
                    troubleName,
                    now));
        }
        return result;
    }

    private AppointmentCardVo toCardVo(Indent indent, ConsultingProfile profile, UserEntity user,
                                       String troubleName, LocalDateTime now) {
        LocalDateTime effective = AppointmentWorkbenchSupport.resolveEffectiveAppointTime(indent);
        long leftMinutes = AppointmentWorkbenchSupport.computeLeftMinutes(now, effective);

        AppointmentCardVo vo = new AppointmentCardVo();
        vo.setOrderId(indent.getId());
        vo.setTime(effective == null ? "" : effective.format(TIME_FMT));
        vo.setCategory(troubleName);
        vo.setTroubleName(troubleName);
        vo.setConsultType(indent.getConsultType());
        vo.setConsultTypeText(IndentOrderSupport.consultTypeText(indent.getConsultType()));
        vo.setOrderStatus(indent.getOrderStatus());
        vo.setLeftMinutes(leftMinutes);
        vo.setLeftText(AppointmentWorkbenchSupport.formatLeftText(leftMinutes, indent.getOrderStatus()));
        if (profile != null) {
            vo.setUserName(profile.getName());
            vo.setUserSex(profile.getSex());
            vo.setUserAge(profile.getAge());
        }
        if (user != null) {
            vo.setUserAvatar(user.getAvatar());
            if (Objects.equals(indent.getConsultType(), ConsultType.PHONE.getCode())
                    && IndentOrderSupport.isPhoneVisibleStatus(indent.getOrderStatus())) {
                vo.setPhoneNumber(user.getPhone());
            }
        }
        vo.setDescription(indent.getDescription());
        vo.setImageUrls(parseImagesJson(indent.getImagesJson()));
        vo.setAppointTime(effective);
        return vo;
    }

    private AppointmentInfoVo toInfoVo(Indent indent, String troubleName) {
        ConsultingProfile profile = indent.getProfileId() == null
                ? null : iConsultingProfileService.getById(indent.getProfileId());
        UserEntity user = indent.getUserId() == null ? null : iUserService.getById(indent.getUserId());

        AppointmentInfoVo vo = new AppointmentInfoVo();
        AppointmentCardVo card = toCardVo(indent, profile, user, troubleName, LocalDateTime.now());
        vo.setOrderId(card.getOrderId());
        vo.setTime(card.getTime());
        vo.setCategory(card.getCategory());
        vo.setTroubleName(card.getTroubleName());
        vo.setConsultType(card.getConsultType());
        vo.setConsultTypeText(card.getConsultTypeText());
        vo.setOrderStatus(card.getOrderStatus());
        vo.setLeftMinutes(card.getLeftMinutes());
        vo.setLeftText(card.getLeftText());
        vo.setUserName(card.getUserName());
        vo.setUserSex(card.getUserSex());
        vo.setUserAge(card.getUserAge());
        vo.setUserAvatar(card.getUserAvatar());
        vo.setDescription(card.getDescription());
        vo.setImageUrls(card.getImageUrls());
        vo.setAppointTime(card.getAppointTime());
        vo.setPhoneNumber(card.getPhoneNumber());
        vo.setSessionId(indent.getSessionId());
        boolean canOperate = Objects.equals(indent.getOrderStatus(), OrderStatus.PENDING_CONSULT.getCode());
        vo.setCanChangeTime(canOperate);
        vo.setCanStart(canOperate);
        return vo;
    }

    private String loadPrimaryTroubleName(Long practitionerId) {
        PractitionerTrouble relation = iPractitionerTroubleService.getOne(new LambdaQueryWrapper<PractitionerTrouble>()
                .eq(PractitionerTrouble::getPractitionerId, practitionerId)
                .orderByAsc(PractitionerTrouble::getId)
                .last("LIMIT 1"));
        if (relation == null || relation.getTroubleId() == null) {
            return "";
        }
        Trouble trouble = iTroubleService.getById(relation.getTroubleId());
        return trouble == null || trouble.getName() == null ? "" : trouble.getName();
    }

    private Map<Long, ConsultingProfile> loadProfileMap(List<Indent> indents) {
        List<Long> ids = indents.stream().map(Indent::getProfileId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return iConsultingProfileService.listByIds(ids).stream()
                .collect(Collectors.toMap(ConsultingProfile::getId, p -> p, (a, b) -> a));
    }

    private Map<Long, UserEntity> loadUserMap(List<Indent> indents) {
        List<Long> ids = indents.stream().map(Indent::getUserId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return iUserService.listByIds(ids).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u, (a, b) -> a));
    }

    private List<String> parseImagesJson(String imagesJson) {
        if (StringUtils.isBlank(imagesJson)) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(imagesJson, new TypeReference<List<String>>() {
            });
        } catch (JsonProcessingException e) {
            return Collections.emptyList();
        }
    }

    private LocalDate parseDate(String date) {
        if (StringUtils.isBlank(date)) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        try {
            return LocalDate.parse(date.trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        } catch (DateTimeParseException ex) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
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

    private LocalDateTime parseAppointTime(String appointTime) {
        try {
            return LocalDateTime.parse(appointTime.trim(), APPOINT_FMT);
        } catch (DateTimeParseException ex) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
    }

    private void releaseSlot(Long practitionerId, LocalDateTime startTime, Long orderId) {
        if (startTime == null) {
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
