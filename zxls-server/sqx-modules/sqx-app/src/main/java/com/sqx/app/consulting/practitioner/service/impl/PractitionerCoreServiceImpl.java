package com.sqx.app.consulting.practitioner.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.consulting.appointment.domain.vo.AppointmentDaySummaryVo;
import com.sqx.app.consulting.appointment.service.AppointmentBizService;
import com.sqx.app.consulting.common.enums.AuditStatus;
import com.sqx.app.consulting.common.enums.ConsultingBizError;
import com.sqx.app.consulting.common.enums.OrderStatus;
import com.sqx.app.consulting.evaluate.db.service.IEvaluateService;
import com.sqx.app.consulting.evaluate.domain.entity.Evaluate;
import com.sqx.app.consulting.follow.db.service.IUserFollowService;
import com.sqx.app.consulting.follow.domain.entity.UserFollow;
import com.sqx.app.consulting.indent.db.service.IIndentService;
import com.sqx.app.consulting.indent.domain.entity.Indent;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerTroubleService;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerApplyBo;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerInfoBo;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerOnlineStatusBo;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerPriceUpdateBo;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import com.sqx.app.consulting.practitioner.domain.entity.PractitionerTrouble;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerApplyVo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerCommentPreviewVo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerInfoVo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerMyApplyVo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerMyStatusVo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerPriceLimitVo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerTitleDictGroupVo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerTitleDictItemVo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerTroubleTagVo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerWorkbenchSummaryVo;
import com.sqx.app.consulting.practitioner.domain.vo.WorkbenchTodoDayVo;
import com.sqx.app.consulting.practitioner.service.PractitionerCoreService;
import com.sqx.app.consulting.practitioner.support.PhoneMaskUtil;
import com.sqx.app.consulting.practitioner.support.PractitionerPriceSupport;
import com.sqx.app.consulting.professionalTitle.db.service.IProfessionalTitleService;
import com.sqx.app.consulting.professionalTitle.db.service.IProfessionalTitleTypeService;
import com.sqx.app.consulting.professionalTitle.domain.entity.ProfessionalTitle;
import com.sqx.app.consulting.professionalTitle.domain.entity.ProfessionalTitleType;
import com.sqx.app.consulting.trouble.db.service.ITroubleService;
import com.sqx.app.consulting.trouble.domain.entity.Trouble;
import com.sqx.app.consulting.indent.support.IndentOrderSupport;
import com.sqx.app.utils.DateUtil;
import com.sqx.app.utils.model.StartAndEndTime;
import com.sqx.app.wallet.constants.WalletConstant;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.app.wallet.wallet.domain.entity.UserWallet;
import com.sqx.app.vip.order.support.VipSupport;
import com.sqx.common.core.exception.BizException;
import com.sqx.system.db.service.ISysConfigService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 律师详情 / 入驻 / 工作台服务实现
 */
@Service
public class PractitionerCoreServiceImpl implements PractitionerCoreService {

    private static final int COMMENT_PREVIEW_LIMIT = 5;
    private static final DateTimeFormatter MONTH_DAY = DateTimeFormatter.ofPattern("M月d日");
    private static final DateTimeFormatter HM = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Resource
    private IPractitionerService iPractitionerService;
    @Resource
    private IPractitionerTroubleService iPractitionerTroubleService;
    @Resource
    private ITroubleService iTroubleService;
    @Resource
    private IProfessionalTitleTypeService iProfessionalTitleTypeService;
    @Resource
    private IProfessionalTitleService iProfessionalTitleService;
    @Resource
    private IUserFollowService iUserFollowService;
    @Resource
    private IEvaluateService iEvaluateService;
    @Resource
    private IIndentService iIndentService;
    @Resource
    private IUserWalletService iUserWalletService;
    @Resource
    private IUserWalletTransactionService iUserWalletTransactionService;
    @Resource
    private IUserService iUserService;
    @Resource
    private AppointmentBizService appointmentBizService;
    @Resource
    private ISysConfigService iSysConfigService;

    @Override
    public PractitionerInfoVo info(PractitionerInfoBo bo, Long userId) {
        Practitioner practitioner = iPractitionerService.getById(bo.getId());
        if (practitioner == null || !AuditStatus.APPROVED.getCode().equals(practitioner.getAuditStatus())) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return assembleInfoVo(practitioner, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PractitionerApplyVo apply(PractitionerApplyBo bo, Long userId) {
        validateApplyBo(bo);

        UserEntity user = iUserService.getById(userId);
        if (user == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }

        Practitioner existing = findByUserId(userId);
        if (existing != null) {
            if (AuditStatus.PENDING.getCode().equals(existing.getAuditStatus())) {
                throw new BizException(ConsultingBizError.DUPLICATE_APPLY);
            }
            if (AuditStatus.APPROVED.getCode().equals(existing.getAuditStatus())) {
                throw new BizException("已通过审核，如需修改请联系平台");
            }
        }

        Practitioner practitioner = existing != null ? existing : new Practitioner();
        practitioner.setUserId(userId);
        practitioner.setAvatar(bo.getAvatar());
        practitioner.setName(bo.getName().trim());
        practitioner.setIdCard(bo.getIdCardNumber().trim());
        practitioner.setSex(bo.getSex());
        practitioner.setIntroduction(bo.getIntroduction().trim());
        practitioner.setIdCardFrontUrl(bo.getIdCardFrontUrl());
        practitioner.setIdCardBackUrl(bo.getIdCardBackUrl());
        practitioner.setTitles(String.join("、", bo.getTitleNames()));
        practitioner.setTitleCodes(JSON.toJSONString(bo.getTitleCodes()));
        practitioner.setCertificateUrls(JSON.toJSONString(bo.getCertificateUrls()));
        practitioner.setPhone(user.getPhone());
        practitioner.setWorkYears(bo.getWorkYears());
        practitioner.setCityCode(bo.getCityCode().trim());
        practitioner.setCityName(bo.getCityName().trim());
        practitioner.setAuditStatus(AuditStatus.PENDING.getCode());
        practitioner.setRejectReason(null);
        applyQuotedPrices(practitioner, bo.getGraphicPrice(), bo.getPhonePrice());

        if (existing == null) {
            practitioner.setOnlineStatus(0);
            practitioner.setServiceCount(0);
            iPractitionerService.save(practitioner);
        } else {
            iPractitionerService.updateById(practitioner);
            iPractitionerTroubleService.remove(new QueryWrapper<PractitionerTrouble>().lambda()
                    .eq(PractitionerTrouble::getPractitionerId, practitioner.getId()));
        }

        saveTroubleRelations(practitioner.getId(), bo.getTroubleIds());

        PractitionerApplyVo vo = new PractitionerApplyVo();
        vo.setPractitionerId(practitioner.getId());
        vo.setAuditStatus(AuditStatus.PENDING.getCode());
        return vo;
    }

    @Override
    public PractitionerMyStatusVo myStatus(Long userId) {
        Practitioner practitioner = findByUserId(userId);
        PractitionerMyStatusVo vo = new PractitionerMyStatusVo();
        if (practitioner == null) {
            vo.setPractitionerId(null);
            vo.setAuditStatus(AuditStatus.NOT_APPLIED.getCode());
            vo.setCertified(false);
            return vo;
        }
        vo.setPractitionerId(practitioner.getId());
        vo.setAuditStatus(practitioner.getAuditStatus());
        vo.setRejectReason(practitioner.getRejectReason());
        vo.setName(practitioner.getName());
        vo.setAvatar(practitioner.getAvatar());
        vo.setProfessionalTitle(practitioner.getTitles());
        vo.setCertified(AuditStatus.APPROVED.getCode().equals(practitioner.getAuditStatus()));
        return vo;
    }

    @Override
    public PractitionerMyApplyVo myApply(Long userId) {
        Practitioner practitioner = findByUserId(userId);
        PractitionerMyApplyVo vo = new PractitionerMyApplyVo();
        if (practitioner == null) {
            vo.setPractitionerId(null);
            vo.setAuditStatus(AuditStatus.NOT_APPLIED.getCode());
            vo.setTroubleIds(Collections.emptyList());
            vo.setTitleCodes(Collections.emptyList());
            vo.setTitleNames(Collections.emptyList());
            vo.setCertificateUrls(Collections.emptyList());
            fillPriceLimit(vo);
            return vo;
        }
        vo.setPractitionerId(practitioner.getId());
        vo.setAuditStatus(practitioner.getAuditStatus());
        vo.setRejectReason(practitioner.getRejectReason());
        vo.setAvatar(practitioner.getAvatar());
        vo.setName(practitioner.getName());
        vo.setIdCardNumber(practitioner.getIdCard());
        vo.setSex(practitioner.getSex());
        vo.setIntroduction(practitioner.getIntroduction());
        vo.setIdCardFrontUrl(practitioner.getIdCardFrontUrl());
        vo.setIdCardBackUrl(practitioner.getIdCardBackUrl());
        vo.setTroubleIds(loadTroubleIds(practitioner.getId()));
        vo.setTitleCodes(parseStringList(practitioner.getTitleCodes()));
        vo.setTitleNames(splitTitles(practitioner.getTitles()));
        vo.setCertificateUrls(parseStringList(practitioner.getCertificateUrls()));
        vo.setGraphicPrice(practitioner.getGraphicPrice());
        vo.setPhonePrice(practitioner.getPhonePrice());
        vo.setWorkYears(practitioner.getWorkYears());
        vo.setCityCode(practitioner.getCityCode());
        vo.setCityName(practitioner.getCityName());
        fillPriceLimit(vo);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePrice(PractitionerPriceUpdateBo bo, Long userId) {
        Practitioner practitioner = requireApprovedPractitioner(userId);
        Practitioner update = new Practitioner();
        update.setId(practitioner.getId());
        applyQuotedPrices(update, bo.getGraphicPrice(), bo.getPhonePrice());
        iPractitionerService.updateById(update);
    }

    @Override
    public List<PractitionerTitleDictGroupVo> titleDict() {
        List<ProfessionalTitleType> types = iProfessionalTitleTypeService.list(
                new QueryWrapper<ProfessionalTitleType>().lambda().orderByAsc(ProfessionalTitleType::getId));
        if (CollectionUtils.isEmpty(types)) {
            return Collections.emptyList();
        }
        List<ProfessionalTitle> titles = iProfessionalTitleService.list(
                new QueryWrapper<ProfessionalTitle>().lambda().orderByAsc(ProfessionalTitle::getId));
        Map<Long, List<ProfessionalTitle>> titlesByType = titles.stream()
                .filter(t -> t.getTypeId() != null)
                .collect(Collectors.groupingBy(ProfessionalTitle::getTypeId));

        List<PractitionerTitleDictGroupVo> groups = new ArrayList<>(types.size());
        for (ProfessionalTitleType type : types) {
            PractitionerTitleDictGroupVo group = new PractitionerTitleDictGroupVo();
            group.setTitle(type.getName());
            List<ProfessionalTitle> items = titlesByType.getOrDefault(type.getId(), Collections.emptyList());
            group.setItems(items.stream().map(t -> {
                PractitionerTitleDictItemVo item = new PractitionerTitleDictItemVo();
                item.setCode(String.valueOf(t.getId()));
                item.setName(t.getName());
                return item;
            }).collect(Collectors.toList()));
            groups.add(group);
        }
        return groups;
    }

    @Override
    public PractitionerWorkbenchSummaryVo workbenchSummary(Long userId) {
        Practitioner practitioner = requireApprovedPractitioner(userId);

        Long practitionerId = practitioner.getId();
        PractitionerWorkbenchSummaryVo vo = new PractitionerWorkbenchSummaryVo();
        vo.setName(practitioner.getName());
        vo.setAvatar(practitioner.getAvatar());
        vo.setProfessionalTitle(practitioner.getTitles());
        vo.setCertified(true);
        vo.setOnlineStatus(practitioner.getOnlineStatus() == null ? 0 : practitioner.getOnlineStatus());
        vo.setConsultCount(countConsultOrders(practitionerId));
        vo.setEvaluateCount(iEvaluateService.count(new QueryWrapper<Evaluate>().lambda()
                .eq(Evaluate::getPractitionerId, practitionerId)));
        vo.setFansCount(iUserFollowService.count(new QueryWrapper<UserFollow>().lambda()
                .eq(UserFollow::getPractitionerId, practitionerId)));
        vo.setTodayAppointCount(resolveTodayAppointCount(userId));
        vo.setWalletAmount(resolveWalletAmount(userId));

        LocalDate today = LocalDate.now(DateUtil.BIZ_ZONE);
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime todayEnd = today.plusDays(1).atStartOfDay();
        vo.setTodayPendingCount(countTodayByStatus(practitionerId, todayStart, todayEnd,
                OrderStatus.PENDING_CONSULT.getCode()));
        vo.setTodayConsultingCount(countTodayByStatus(practitionerId, todayStart, todayEnd,
                OrderStatus.CONSULTING.getCode()));
        vo.setTodayFinishedCount(countTodayFinished(practitionerId, todayStart, todayEnd));

        // 昨日数据：评价数 + 收益，均按业务时区「昨天一整天」[00:00, 次日00:00)
        StartAndEndTime yesterday = DateUtil.yesterdayHalfOpen();
        vo.setYesterdayEvaluateCount(iEvaluateService.count(new QueryWrapper<Evaluate>().lambda()
                .eq(Evaluate::getPractitionerId, practitionerId)
                .ge(Evaluate::getCreateTime, yesterday.getStartTime())
                .lt(Evaluate::getCreateTime, yesterday.getEndTime())));
        Long incomeUserId = practitioner.getUserId() != null ? practitioner.getUserId() : userId;
        vo.setYesterdayIncome(sumYesterdayIncome(incomeUserId, yesterday.getStartTime(), yesterday.getEndTime()));

        List<AppointmentDaySummaryVo> days = appointmentBizService.daySummary(null, 3, userId);
        List<WorkbenchTodoDayVo> todoDays = new ArrayList<>();
        String[] dayLabels = {"今天", "明天", "后天"};
        for (int i = 0; i < days.size() && i < 3; i++) {
            AppointmentDaySummaryVo d = days.get(i);
            WorkbenchTodoDayVo todo = new WorkbenchTodoDayVo();
            todo.setDate(d.getDate());
            todo.setDayLabel(dayLabels[i]);
            LocalDate date = LocalDate.parse(d.getDate(), DATE_ISO);
            todo.setDateLabel(date.format(MONTH_DAY));
            todo.setCount(d.getCount() == null ? 0 : d.getCount());
            todoDays.add(todo);
        }
        vo.setTodoDays(todoDays);
        vo.setTodayTodoTip(buildTodayTodoTip(practitionerId, todayStart, todayEnd,
                todoDays.isEmpty() ? 0 : todoDays.get(0).getCount()));
        return vo;
    }

    private long countTodayByStatus(Long practitionerId, LocalDateTime start, LocalDateTime end, Integer status) {
        return iIndentService.count(new QueryWrapper<Indent>().lambda()
                .eq(Indent::getPractitionerId, practitionerId)
                .eq(Indent::getOrderStatus, status)
                .and(w -> applyEffectiveDayRange(w, start, end)));
    }

    private long countTodayFinished(Long practitionerId, LocalDateTime start, LocalDateTime end) {
        return iIndentService.count(new QueryWrapper<Indent>().lambda()
                .eq(Indent::getPractitionerId, practitionerId)
                .in(Indent::getOrderStatus, Arrays.asList(
                        OrderStatus.PENDING_EVALUATE.getCode(),
                        OrderStatus.COMPLETED.getCode()))
                .and(w -> applyEffectiveDayRange(w, start, end)));
    }

    /**
     * 与预约工作台一致：有预约时间按预约日，未选时间（协商档）按下单日。
     */
    private LambdaQueryWrapper<Indent> applyEffectiveDayRange(LambdaQueryWrapper<Indent> w,
                                                              LocalDateTime start, LocalDateTime end) {
        return w.ge(Indent::getAppointTime, start).lt(Indent::getAppointTime, end)
                .or(sub -> sub.isNull(Indent::getAppointTime)
                        .ge(Indent::getCreateTime, start)
                        .lt(Indent::getCreateTime, end));
    }

    private BigDecimal sumYesterdayIncome(Long userId, LocalDateTime start, LocalDateTime end) {
        List<UserWalletTransaction> list = iUserWalletTransactionService.list(new QueryWrapper<UserWalletTransaction>().lambda()
                .eq(UserWalletTransaction::getUserId, userId)
                .eq(UserWalletTransaction::getDetailRole, WalletConstant.DETAIL_ROLE_PRACTITIONER)
                .eq(UserWalletTransaction::getDirection, WalletConstant.DIRECTION_IN)
                .eq(UserWalletTransaction::getStatus, WalletConstant.TX_STATUS_DONE)
                .ge(UserWalletTransaction::getCreateTime, start)
                .lt(UserWalletTransaction::getCreateTime, end));
        if (CollectionUtils.isEmpty(list)) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal sum = BigDecimal.ZERO;
        for (UserWalletTransaction tx : list) {
            if (tx.getAmount() != null) {
                sum = sum.add(tx.getAmount());
            }
        }
        return sum.setScale(2, RoundingMode.HALF_UP);
    }

    private String buildTodayTodoTip(Long practitionerId, LocalDateTime start, LocalDateTime end, Integer todayCount) {
        int count = todayCount == null ? 0 : todayCount;
        if (count <= 0) {
            return "今日暂无预约，等待用户下单";
        }
        List<Indent> pending = iIndentService.list(new QueryWrapper<Indent>().lambda()
                .eq(Indent::getPractitionerId, practitionerId)
                .eq(Indent::getOrderStatus, OrderStatus.PENDING_CONSULT.getCode())
                .and(w -> applyEffectiveDayRange(w, start, end))
                .orderByAsc(Indent::getAppointTime)
                .orderByAsc(Indent::getCreateTime)
                .last("LIMIT 1"));
        if (CollectionUtils.isEmpty(pending)) {
            pending = iIndentService.list(new QueryWrapper<Indent>().lambda()
                    .eq(Indent::getPractitionerId, practitionerId)
                    .and(w -> applyEffectiveDayRange(w, start, end))
                    .orderByAsc(Indent::getAppointTime)
                    .orderByAsc(Indent::getCreateTime)
                    .last("LIMIT 1"));
        }
        if (CollectionUtils.isEmpty(pending)) {
            return "今日共有 " + count + " 位当事人";
        }
        Indent next = pending.get(0);
        String time = next.getAppointTime() == null ? "" : next.getAppointTime().format(HM);
        String userName = "用户";
        if (next.getUserId() != null) {
            UserEntity user = iUserService.getById(next.getUserId());
            if (user != null && StringUtils.isNotBlank(user.getUserName())) {
                userName = user.getUserName();
            }
        }
        String typeText = IndentOrderSupport.consultTypeText(next.getConsultType());
        if (StringUtils.isBlank(typeText)) {
            typeText = "咨询";
        } else if (!typeText.endsWith("接诊") && !typeText.endsWith("咨询")) {
            typeText = typeText + "接诊";
        } else if (typeText.endsWith("咨询")) {
            typeText = typeText.replace("咨询", "接诊");
        }
        return "今日共有 " + count + " 位当事人 " + time + " 【" + userName + "】 " + typeText;
    }

    @Override
    public void updateOnlineStatus(PractitionerOnlineStatusBo bo, Long userId) {
        Practitioner practitioner = requireApprovedPractitioner(userId);
        if (bo.getOnlineStatus() == null || (bo.getOnlineStatus() != 0 && bo.getOnlineStatus() != 1)) {
            throw new BizException("在线状态仅支持0或1");
        }
        Practitioner update = new Practitioner();
        update.setId(practitioner.getId());
        update.setOnlineStatus(bo.getOnlineStatus());
        iPractitionerService.updateById(update);
    }

    private void validateApplyBo(PractitionerApplyBo bo) {
        if (!Boolean.TRUE.equals(bo.getAgreeFlag())) {
            throw new BizException("请阅读并同意协议");
        }
        if (CollectionUtils.size(bo.getCertificateUrls()) > 5) {
            throw new BizException("证书图片最多5张");
        }
        if (CollectionUtils.size(bo.getTitleCodes()) != CollectionUtils.size(bo.getTitleNames())) {
            throw new BizException("职称编码与名称数量不一致");
        }
        if (bo.getWorkYears() == null || bo.getWorkYears() < 1 || bo.getWorkYears() > 50) {
            throw new BizException("请填写有效的从业年限（正整数 1～50）");
        }
        List<Long> uniqueTroubleIds = bo.getTroubleIds().stream()
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (uniqueTroubleIds.isEmpty()) {
            throw new BizException("擅长领域不能为空");
        }
        bo.setTroubleIds(uniqueTroubleIds);
        List<Trouble> troubles = iTroubleService.listByIds(uniqueTroubleIds);
        if (troubles.size() != uniqueTroubleIds.size()) {
            throw new BizException("擅长领域不存在");
        }
        applyQuotedPrices(new Practitioner(), bo.getGraphicPrice(), bo.getPhonePrice());
    }

    private void applyQuotedPrices(Practitioner practitioner, BigDecimal graphicPrice, BigDecimal phonePrice) {
        PractitionerPriceLimitVo limit = PractitionerPriceSupport.load(iSysConfigService);
        practitioner.setGraphicPrice(PractitionerPriceSupport.requireQuoted(
                graphicPrice, limit.getGraphicPriceMin(), limit.getGraphicPriceMax(), "图文咨询价格"));
        practitioner.setPhonePrice(PractitionerPriceSupport.requireQuoted(
                phonePrice, limit.getPhonePriceMin(), limit.getPhonePriceMax(), "电话咨询价格"));
    }

    private void fillPriceLimit(PractitionerMyApplyVo vo) {
        PractitionerPriceLimitVo limit = PractitionerPriceSupport.load(iSysConfigService);
        vo.setGraphicPriceMin(limit.getGraphicPriceMin());
        vo.setGraphicPriceMax(limit.getGraphicPriceMax());
        vo.setPhonePriceMin(limit.getPhonePriceMin());
        vo.setPhonePriceMax(limit.getPhonePriceMax());
    }

    private void saveTroubleRelations(Long practitionerId, List<Long> troubleIds) {
        for (Long troubleId : troubleIds) {
            PractitionerTrouble relation = new PractitionerTrouble();
            relation.setPractitionerId(practitionerId);
            relation.setTroubleId(troubleId);
            iPractitionerTroubleService.save(relation);
        }
    }

    private Practitioner findByUserId(Long userId) {
        return iPractitionerService.getOne(new QueryWrapper<Practitioner>().lambda()
                .eq(Practitioner::getUserId, userId)
                .last("LIMIT 1"));
    }

    private List<Long> loadTroubleIds(Long practitionerId) {
        List<PractitionerTrouble> relations = iPractitionerTroubleService.list(new QueryWrapper<PractitionerTrouble>().lambda()
                .eq(PractitionerTrouble::getPractitionerId, practitionerId));
        if (CollectionUtils.isEmpty(relations)) {
            return Collections.emptyList();
        }
        return relations.stream()
                .map(PractitionerTrouble::getTroubleId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private List<String> parseStringList(String json) {
        if (StringUtils.isBlank(json)) {
            return Collections.emptyList();
        }
        List<String> list = JSON.parseArray(json, String.class);
        return list == null ? Collections.emptyList() : list;
    }

    private List<String> splitTitles(String titles) {
        if (StringUtils.isBlank(titles)) {
            return Collections.emptyList();
        }
        return Arrays.stream(titles.split("、"))
                .map(String::trim)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());
    }

    private Practitioner requireApprovedPractitioner(Long userId) {
        Practitioner practitioner = findByUserId(userId);
        if (practitioner == null || !AuditStatus.APPROVED.getCode().equals(practitioner.getAuditStatus())) {
            throw new BizException(ConsultingBizError.NOT_CERTIFIED_PRACTITIONER);
        }
        return practitioner;
    }

    private PractitionerInfoVo assembleInfoVo(Practitioner practitioner, Long userId) {
        PractitionerInfoVo vo = new PractitionerInfoVo();
        vo.setId(practitioner.getId());
        vo.setName(practitioner.getName());
        vo.setAvatar(practitioner.getAvatar());
        vo.setSex(practitioner.getSex());
        vo.setAuditStatus(practitioner.getAuditStatus());
        vo.setCertified(true);
        vo.setProfessionalTitle(practitioner.getTitles());
        vo.setCertificateUrls(parseStringList(practitioner.getCertificateUrls()));
        vo.setIntroduction(practitioner.getIntroduction());
        vo.setDescription(practitioner.getIntroduction());
        vo.setWorkYears(practitioner.getWorkYears());
        vo.setLicenseYear(practitioner.getWorkYears());
        vo.setServiceCount(practitioner.getServiceCount());
        vo.setServed(practitioner.getServiceCount());
        vo.setFinalScore(practitioner.getScore());
        vo.setGoodRate(resolveGoodRate(practitioner.getScore()));
        vo.setOnlineStatus(practitioner.getOnlineStatus());
        vo.setGraphicPrice(practitioner.getGraphicPrice());
        vo.setPhonePrice(practitioner.getPhonePrice());
        vo.setPhoneMask(PhoneMaskUtil.mask(practitioner.getPhone()));
        vo.setUserId(practitioner.getUserId());

        List<PractitionerTroubleTagVo> tags = loadTroubleTags(practitioner.getId());
        vo.setTroubles(tags);
        vo.setTroubleDescs(loadTroubleDescs(practitioner.getId()));

        long followCount = iUserFollowService.count(new QueryWrapper<UserFollow>().lambda()
                .eq(UserFollow::getPractitionerId, practitioner.getId()));
        vo.setFollowCount(followCount);

        boolean followed = false;
        if (userId != null) {
            followed = iUserFollowService.count(new QueryWrapper<UserFollow>().lambda()
                    .eq(UserFollow::getUserId, userId)
                    .eq(UserFollow::getPractitionerId, practitioner.getId())) > 0;
        }
        vo.setFollow(followed);
        vo.setIsFollow(followed);
        vo.setCommentPreview(loadCommentPreview(practitioner.getId()));
        if (practitioner.getUserId() != null) {
            UserEntity practitionerUser = iUserService.getById(practitioner.getUserId());
            vo.setIsVip(VipSupport.isActivePractitionerVip(practitionerUser));
        } else {
            vo.setIsVip(false);
        }
        return vo;
    }

    private BigDecimal resolveGoodRate(BigDecimal score) {
        if (score == null) {
            return BigDecimal.ZERO;
        }
        return score.multiply(BigDecimal.valueOf(20)).setScale(1, RoundingMode.HALF_UP);
    }

    private List<PractitionerTroubleTagVo> loadTroubleTags(Long practitionerId) {
        List<PractitionerTrouble> relations = iPractitionerTroubleService.list(new QueryWrapper<PractitionerTrouble>().lambda()
                .eq(PractitionerTrouble::getPractitionerId, practitionerId));
        if (CollectionUtils.isEmpty(relations)) {
            return Collections.emptyList();
        }
        Map<Long, Trouble> troubleMap = iTroubleService.listByIds(relations.stream()
                        .map(PractitionerTrouble::getTroubleId).collect(Collectors.toSet())).stream()
                .collect(Collectors.toMap(Trouble::getId, item -> item, (a, b) -> a));
        List<PractitionerTroubleTagVo> tags = new ArrayList<>();
        for (PractitionerTrouble relation : relations) {
            Trouble trouble = troubleMap.get(relation.getTroubleId());
            if (trouble == null) {
                continue;
            }
            PractitionerTroubleTagVo tag = new PractitionerTroubleTagVo();
            tag.setTroubleId(trouble.getId());
            tag.setTroubleName(trouble.getName());
            tags.add(tag);
        }
        return tags;
    }

    private List<String> loadTroubleDescs(Long practitionerId) {
        List<PractitionerTrouble> relations = iPractitionerTroubleService.list(new QueryWrapper<PractitionerTrouble>().lambda()
                .eq(PractitionerTrouble::getPractitionerId, practitionerId));
        if (CollectionUtils.isEmpty(relations)) {
            return Collections.emptyList();
        }
        Map<Long, Trouble> troubleMap = iTroubleService.listByIds(relations.stream()
                        .map(PractitionerTrouble::getTroubleId).collect(Collectors.toSet())).stream()
                .collect(Collectors.toMap(Trouble::getId, item -> item, (a, b) -> a));
        List<String> descs = new ArrayList<>();
        for (PractitionerTrouble relation : relations) {
            Trouble trouble = troubleMap.get(relation.getTroubleId());
            if (trouble != null && StringUtils.isNotBlank(trouble.getDescription())) {
                descs.add(trouble.getDescription());
            }
        }
        return descs;
    }

    private List<PractitionerCommentPreviewVo> loadCommentPreview(Long practitionerId) {
        List<Evaluate> evaluates = iEvaluateService.list(new QueryWrapper<Evaluate>().lambda()
                .eq(Evaluate::getPractitionerId, practitionerId)
                .orderByDesc(Evaluate::getCreateTime)
                .last("LIMIT " + COMMENT_PREVIEW_LIMIT));
        if (CollectionUtils.isEmpty(evaluates)) {
            return Collections.emptyList();
        }

        List<Long> userIds = evaluates.stream().map(Evaluate::getUserId).filter(Objects::nonNull).distinct()
                .collect(Collectors.toList());
        Map<Long, UserEntity> userMap = CollectionUtils.isEmpty(userIds)
                ? Collections.emptyMap()
                : iUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, item -> item, (a, b) -> a));

        List<PractitionerCommentPreviewVo> previews = new ArrayList<>(evaluates.size());
        for (Evaluate evaluate : evaluates) {
            PractitionerCommentPreviewVo preview = new PractitionerCommentPreviewVo();
            preview.setId(evaluate.getId());
            preview.setStar(evaluate.getStar());
            preview.setSatisfactionFlag(evaluate.getStar());
            preview.setTags(evaluate.getTags());
            preview.setContent(evaluate.getContent());
            preview.setConsultType(evaluate.getConsultType());
            preview.setCreateTime(evaluate.getCreateTime());

            UserEntity user = userMap.get(evaluate.getUserId());
            if (user != null) {
                preview.setUserAvatar(user.getAvatar());
                preview.setUserName(maskUserName(user.getUserName(), user.getPhone()));
                preview.setIsVip(user.getIsVip() != null && user.getIsVip() == 1);
            }
            previews.add(preview);
        }
        return previews;
    }

    private String maskUserName(String userName, String phone) {
        if (StringUtils.isNotBlank(userName)) {
            if (userName.length() <= 1) {
                return userName + "*";
            }
            return userName.charAt(0) + "**";
        }
        return PhoneMaskUtil.mask(phone);
    }

    private long countConsultOrders(Long practitionerId) {
        return iIndentService.count(new QueryWrapper<Indent>().lambda()
                .eq(Indent::getPractitionerId, practitionerId)
                .in(Indent::getOrderStatus, Arrays.asList(
                        OrderStatus.PENDING_CONSULT.getCode(),
                        OrderStatus.CONSULTING.getCode(),
                        OrderStatus.PENDING_EVALUATE.getCode(),
                        OrderStatus.COMPLETED.getCode()
                )));
    }

    private long resolveTodayAppointCount(Long userId) {
        List<AppointmentDaySummaryVo> days = appointmentBizService.daySummary(null, 1, userId);
        if (CollectionUtils.isEmpty(days) || days.get(0).getCount() == null) {
            return 0L;
        }
        return days.get(0).getCount();
    }

    private BigDecimal resolveWalletAmount(Long userId) {
        UserWallet wallet = iUserWalletService.getOne(new QueryWrapper<UserWallet>().lambda()
                .eq(UserWallet::getUserId, userId)
                .last("LIMIT 1"));
        if (wallet == null || wallet.getIncomeAmount() == null) {
            return BigDecimal.ZERO;
        }
        return wallet.getIncomeAmount();
    }
}
