package com.sqx.app.consulting.dashboard.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.user.db.service.IUserLogoffRequestService;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.user.domain.entity.UserLogoffRequest;
import com.sqx.app.consulting.common.enums.AuditStatus;
import com.sqx.app.consulting.common.enums.ConsultType;
import com.sqx.app.consulting.common.enums.OrderStatus;
import com.sqx.app.consulting.dashboard.domain.bo.DashboardRangeBo;
import com.sqx.app.consulting.dashboard.domain.vo.AdminDashboardVo;
import com.sqx.app.consulting.dashboard.domain.vo.DashboardBarVo;
import com.sqx.app.consulting.dashboard.domain.vo.DashboardPieVo;
import com.sqx.app.consulting.dashboard.domain.vo.DashboardRankVo;
import com.sqx.app.consulting.dashboard.domain.vo.DashboardSummaryVo;
import com.sqx.app.consulting.dashboard.domain.vo.DashboardTodoVo;
import com.sqx.app.consulting.dashboard.domain.vo.DashboardTrendVo;
import com.sqx.app.consulting.dashboard.service.AdminDashboardService;
import com.sqx.app.consulting.dashboard.support.DashboardRangeResolver;
import com.sqx.app.consulting.feedback.db.service.IFeedbackService;
import com.sqx.app.consulting.feedback.domain.entity.Feedback;
import com.sqx.app.consulting.indent.db.service.IIndentService;
import com.sqx.app.consulting.indent.domain.entity.Indent;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import com.sqx.app.consulting.report.db.service.IReportService;
import com.sqx.app.consulting.report.domain.entity.Report;
import com.sqx.app.referral.commission.db.service.IReferralCommissionService;
import com.sqx.app.referral.commission.domain.entity.ReferralCommission;
import com.sqx.app.referral.withdraw.db.service.IWithdrawRecordService;
import com.sqx.app.referral.withdraw.domain.entity.WithdrawRecord;
import com.sqx.app.vip.order.db.service.IVipOrderService;
import com.sqx.app.vip.order.domain.entity.VipOrder;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 管理端经营看板
 */
@Service
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private static final List<Integer> PAID_STATUSES = Arrays.asList(
            OrderStatus.PENDING_CONSULT.getCode(),
            OrderStatus.CONSULTING.getCode(),
            OrderStatus.PENDING_EVALUATE.getCode(),
            OrderStatus.COMPLETED.getCode(),
            OrderStatus.REFUNDING.getCode(),
            OrderStatus.REFUNDED.getCode()
    );

    private static final int VIP_ORDER_PAID = 1;
    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final int RANK_LIMIT = 10;

    @Resource
    private IIndentService iIndentService;
    @Resource
    private IUserService iUserService;
    @Resource
    private IPractitionerService iPractitionerService;
    @Resource
    private IWithdrawRecordService iWithdrawRecordService;
    @Resource
    private IReportService iReportService;
    @Resource
    private IFeedbackService iFeedbackService;
    @Resource
    private IVipOrderService iVipOrderService;
    @Resource
    private IReferralCommissionService iReferralCommissionService;
    @Resource
    private IUserLogoffRequestService iUserLogoffRequestService;

    @Override
    public AdminDashboardVo overview() {
        LocalDateTime dayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime dayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        AdminDashboardVo vo = new AdminDashboardVo();
        vo.setTodayGmv(sumPayAmount(dayStart, dayEnd));
        vo.setTotalGmv(sumPayAmount(null, null));
        vo.setTodayOrderCount(iIndentService.count(new LambdaQueryWrapper<Indent>()
                .ge(Indent::getCreateTime, dayStart).le(Indent::getCreateTime, dayEnd)));
        vo.setTotalOrderCount(iIndentService.count());
        vo.setAppUserTotal(iUserService.count());
        vo.setTodayNewUserCount(iUserService.count(new LambdaQueryWrapper<UserEntity>()
                .ge(UserEntity::getCreateTime, dayStart).le(UserEntity::getCreateTime, dayEnd)));
        vo.setPractitionerTotal(iPractitionerService.count(new LambdaQueryWrapper<Practitioner>()
                .eq(Practitioner::getAuditStatus, AuditStatus.APPROVED.getCode())));
        DashboardTodoVo todo = todo();
        vo.setPendingPractitionerAudit(todo.getPendingPractitionerAudit());
        vo.setPendingRefund(todo.getPendingRefund());
        vo.setPendingWithdraw(todo.getPendingWithdraw());
        vo.setPendingReport(todo.getPendingReport());
        vo.setPendingFeedback(todo.getPendingFeedback());
        vo.setTodayRefundAmount(sumRefundAmount(dayStart, dayEnd));
        vo.setPendingSettleCount(todo.getPendingSettleCount());
        vo.setTodayVipOrderCount(countVipOrders(dayStart, dayEnd));
        vo.setTodayCommissionAmount(sumCommissionAmount(dayStart, dayEnd));
        vo.setOverduePendingConsult(todo.getOverduePendingConsult());
        vo.setPendingLogoff(todo.getPendingLogoff());
        vo.setPendingAppeal(todo.getPendingAppeal());
        return vo;
    }

    @Override
    public DashboardSummaryVo summary(DashboardRangeBo bo) {
        DashboardRangeResolver.ResolvedRange range = DashboardRangeResolver.resolve(bo);
        LocalDateTime start = range.getStart();
        LocalDateTime end = range.getEnd();

        DashboardSummaryVo vo = new DashboardSummaryVo();
        vo.setGmv(sumPayAmount(start, end));
        vo.setOrderCount(iIndentService.count(new LambdaQueryWrapper<Indent>()
                .ge(Indent::getCreateTime, start).le(Indent::getCreateTime, end)));
        vo.setPaidOrderCount(iIndentService.count(new LambdaQueryWrapper<Indent>()
                .in(Indent::getOrderStatus, PAID_STATUSES)
                .ge(Indent::getCreateTime, start).le(Indent::getCreateTime, end)));
        vo.setNewUserCount(iUserService.count(new LambdaQueryWrapper<UserEntity>()
                .ge(UserEntity::getCreateTime, start).le(UserEntity::getCreateTime, end)));
        vo.setRefundAmount(sumRefundAmount(start, end));
        vo.setRefundCount(iIndentService.count(new LambdaQueryWrapper<Indent>()
                .eq(Indent::getOrderStatus, OrderStatus.REFUNDED.getCode())
                .ge(Indent::getRefundTime, start).le(Indent::getRefundTime, end)));
        vo.setVipOrderCount(countVipOrders(start, end));
        vo.setCommissionAmount(sumCommissionAmount(start, end));
        vo.setAppUserTotal(iUserService.count());
        vo.setPractitionerTotal(iPractitionerService.count(new LambdaQueryWrapper<Practitioner>()
                .eq(Practitioner::getAuditStatus, AuditStatus.APPROVED.getCode())));
        return vo;
    }

    @Override
    public DashboardTodoVo todo() {
        DashboardTodoVo vo = new DashboardTodoVo();
        vo.setPendingPractitionerAudit(iPractitionerService.count(new LambdaQueryWrapper<Practitioner>()
                .eq(Practitioner::getAuditStatus, AuditStatus.PENDING.getCode())));
        vo.setPendingRefund(iIndentService.count(new LambdaQueryWrapper<Indent>()
                .eq(Indent::getOrderStatus, OrderStatus.REFUNDING.getCode())));
        vo.setPendingWithdraw(iWithdrawRecordService.count(new LambdaQueryWrapper<WithdrawRecord>()
                .eq(WithdrawRecord::getStatus, 1)));
        vo.setPendingReport(iReportService.count(new LambdaQueryWrapper<Report>()
                .eq(Report::getStatus, 0)));
        vo.setPendingAppeal(iReportService.count(new LambdaQueryWrapper<Report>()
                .eq(Report::getAppealStatus, 1)));
        vo.setPendingFeedback(iFeedbackService.count(new LambdaQueryWrapper<Feedback>()
                .and(w -> w.eq(Feedback::getStatus, 0).or().isNull(Feedback::getStatus))));
        vo.setPendingSettleCount(iIndentService.count(new LambdaQueryWrapper<Indent>()
                .eq(Indent::getOrderStatus, OrderStatus.COMPLETED.getCode())
                .eq(Indent::getSettlementStatus, 0)));
        vo.setOverduePendingConsult(countOverduePendingConsult());
        vo.setPendingLogoff(iUserLogoffRequestService.count(new LambdaQueryWrapper<UserLogoffRequest>()
                .eq(UserLogoffRequest::getStatus, 0)));
        return vo;
    }

    @Override
    public DashboardTrendVo orderTrend(DashboardRangeBo bo) {
        DashboardRangeResolver.ResolvedRange range = DashboardRangeResolver.resolve(bo);
        List<Indent> indents = iIndentService.list(new LambdaQueryWrapper<Indent>()
                .ge(Indent::getCreateTime, range.getStart())
                .le(Indent::getCreateTime, range.getEnd())
                .select(Indent::getCreateTime, Indent::getPayAmount, Indent::getOrderStatus));

        Map<String, Long> orderByDay = new HashMap<>();
        Map<String, BigDecimal> gmvByDay = new HashMap<>();
        for (Indent indent : indents) {
            if (indent.getCreateTime() == null) {
                continue;
            }
            String day = indent.getCreateTime().toLocalDate().format(DAY_FMT);
            orderByDay.merge(day, 1L, Long::sum);
            if (indent.getOrderStatus() != null && PAID_STATUSES.contains(indent.getOrderStatus())
                    && indent.getPayAmount() != null) {
                gmvByDay.merge(day, indent.getPayAmount(), BigDecimal::add);
            }
        }

        DashboardTrendVo vo = new DashboardTrendVo();
        for (String day : range.getDays()) {
            vo.getDates().add(day);
            vo.getOrderSeries().add(orderByDay.getOrDefault(day, 0L));
            vo.getGmvSeries().add(gmvByDay.getOrDefault(day, BigDecimal.ZERO));
        }
        return vo;
    }

    @Override
    public DashboardPieVo orderPie(DashboardRangeBo bo) {
        DashboardRangeResolver.ResolvedRange range = DashboardRangeResolver.resolve(bo);
        List<Indent> indents = iIndentService.list(new LambdaQueryWrapper<Indent>()
                .ge(Indent::getCreateTime, range.getStart())
                .le(Indent::getCreateTime, range.getEnd())
                .select(Indent::getOrderStatus, Indent::getConsultType));

        Map<String, Long> statusCount = new LinkedHashMap<>();
        for (OrderStatus status : OrderStatus.values()) {
            statusCount.put(status.getDesc(), 0L);
        }
        for (Indent indent : indents) {
            OrderStatus status = OrderStatus.fromCode(indent.getOrderStatus());
            String name = status == null ? "未知" : status.getDesc();
            statusCount.merge(name, 1L, Long::sum);
        }

        DashboardPieVo vo = new DashboardPieVo();
        statusCount.forEach((name, value) -> {
            if (value != null && value > 0) {
                vo.getItems().add(new DashboardPieVo.Slice(name, BigDecimal.valueOf(value)));
            }
        });
        if (vo.getItems().isEmpty()) {
            vo.getItems().add(new DashboardPieVo.Slice("暂无订单", BigDecimal.ZERO));
        }
        return vo;
    }

    @Override
    public DashboardBarVo userBar(DashboardRangeBo bo) {
        DashboardRangeResolver.ResolvedRange range = DashboardRangeResolver.resolve(bo);
        List<UserEntity> users = iUserService.list(new LambdaQueryWrapper<UserEntity>()
                .ge(UserEntity::getCreateTime, range.getStart())
                .le(UserEntity::getCreateTime, range.getEnd())
                .select(UserEntity::getCreateTime));

        Map<String, Long> byDay = new HashMap<>();
        for (UserEntity user : users) {
            if (user.getCreateTime() == null) {
                continue;
            }
            String day = user.getCreateTime().toLocalDate().format(DAY_FMT);
            byDay.merge(day, 1L, Long::sum);
        }

        DashboardBarVo vo = new DashboardBarVo();
        for (String day : range.getDays()) {
            vo.getDates().add(day);
            vo.getNewUserSeries().add(byDay.getOrDefault(day, 0L));
        }
        return vo;
    }

    @Override
    public DashboardRankVo rankList(DashboardRangeBo bo) {
        DashboardRangeResolver.ResolvedRange range = DashboardRangeResolver.resolve(bo);
        List<Indent> paidIndents = iIndentService.list(new LambdaQueryWrapper<Indent>()
                .in(Indent::getOrderStatus, PAID_STATUSES)
                .ge(Indent::getCreateTime, range.getStart())
                .le(Indent::getCreateTime, range.getEnd())
                .select(Indent::getId, Indent::getOrderNo, Indent::getPractitionerId, Indent::getConsultType,
                        Indent::getPayAmount, Indent::getOrderStatus, Indent::getCreateTime));

        Map<Long, List<Indent>> byPractitioner = paidIndents.stream()
                .filter(i -> i.getPractitionerId() != null)
                .collect(Collectors.groupingBy(Indent::getPractitionerId));

        List<Long> practitionerIds = new ArrayList<>(byPractitioner.keySet());
        Map<Long, Practitioner> practitionerMap = practitionerIds.isEmpty()
                ? new HashMap<>()
                : iPractitionerService.listByIds(practitionerIds).stream()
                .collect(Collectors.toMap(Practitioner::getId, p -> p, (a, b) -> a));

        DashboardRankVo vo = new DashboardRankVo();
        List<DashboardRankVo.PractitionerRank> ranks = new ArrayList<>();
        for (Map.Entry<Long, List<Indent>> entry : byPractitioner.entrySet()) {
            DashboardRankVo.PractitionerRank rank = new DashboardRankVo.PractitionerRank();
            rank.setPractitionerId(entry.getKey());
            Practitioner p = practitionerMap.get(entry.getKey());
            rank.setPractitionerName(p == null ? ("律师#" + entry.getKey()) : StringUtils.defaultIfBlank(p.getName(), "律师#" + entry.getKey()));
            rank.setOrderCount((long) entry.getValue().size());
            rank.setGmv(entry.getValue().stream()
                    .map(Indent::getPayAmount)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
            ranks.add(rank);
        }
        ranks.sort(Comparator.comparing(DashboardRankVo.PractitionerRank::getGmv,
                Comparator.nullsLast(Comparator.reverseOrder())));
        if (ranks.size() > RANK_LIMIT) {
            ranks = ranks.subList(0, RANK_LIMIT);
        }
        vo.setPractitionerRanks(ranks);

        List<Indent> topOrders = paidIndents.stream()
                .sorted(Comparator.comparing(Indent::getPayAmount, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(RANK_LIMIT)
                .collect(Collectors.toList());
        List<DashboardRankVo.OrderRank> orderRanks = new ArrayList<>();
        for (Indent indent : topOrders) {
            DashboardRankVo.OrderRank row = new DashboardRankVo.OrderRank();
            row.setOrderId(indent.getId());
            row.setOrderNo(indent.getOrderNo());
            Practitioner p = practitionerMap.get(indent.getPractitionerId());
            row.setPractitionerName(p == null ? "-" : StringUtils.defaultIfBlank(p.getName(), "-"));
            row.setConsultType(indent.getConsultType());
            ConsultType consultType = ConsultType.fromCode(indent.getConsultType());
            row.setConsultTypeName(consultType == null ? "未知" : consultType.getDesc());
            row.setPayAmount(indent.getPayAmount() == null ? BigDecimal.ZERO : indent.getPayAmount());
            row.setOrderStatus(indent.getOrderStatus());
            OrderStatus status = OrderStatus.fromCode(indent.getOrderStatus());
            row.setOrderStatusName(status == null ? "未知" : status.getDesc());
            row.setCreateTime(indent.getCreateTime() == null ? "" : indent.getCreateTime().format(TIME_FMT));
            orderRanks.add(row);
        }
        vo.setOrderRanks(orderRanks);
        return vo;
    }

    private BigDecimal sumPayAmount(LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<Indent> wrapper = new LambdaQueryWrapper<Indent>()
                .in(Indent::getOrderStatus, PAID_STATUSES)
                .select(Indent::getPayAmount);
        if (start != null) {
            wrapper.ge(Indent::getCreateTime, start);
        }
        if (end != null) {
            wrapper.le(Indent::getCreateTime, end);
        }
        return iIndentService.list(wrapper).stream()
                .map(Indent::getPayAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumRefundAmount(LocalDateTime start, LocalDateTime end) {
        return iIndentService.list(new LambdaQueryWrapper<Indent>()
                        .eq(Indent::getOrderStatus, OrderStatus.REFUNDED.getCode())
                        .ge(Indent::getRefundTime, start)
                        .le(Indent::getRefundTime, end)
                        .select(Indent::getPayAmount))
                .stream()
                .map(Indent::getPayAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private long countVipOrders(LocalDateTime start, LocalDateTime end) {
        return iVipOrderService.count(new LambdaQueryWrapper<VipOrder>()
                .eq(VipOrder::getOrderStatus, VIP_ORDER_PAID)
                .ge(VipOrder::getPayTime, start)
                .le(VipOrder::getPayTime, end));
    }

    private BigDecimal sumCommissionAmount(LocalDateTime start, LocalDateTime end) {
        return iReferralCommissionService.list(new LambdaQueryWrapper<ReferralCommission>()
                        .ge(ReferralCommission::getCreateTime, start)
                        .le(ReferralCommission::getCreateTime, end)
                        .select(ReferralCommission::getAmount))
                .stream()
                .map(ReferralCommission::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private long countOverduePendingConsult() {
        LocalDateTime threshold = LocalDateTime.now().minusHours(2);
        return iIndentService.count(new LambdaQueryWrapper<Indent>()
                .eq(Indent::getOrderStatus, OrderStatus.PENDING_CONSULT.getCode())
                .isNotNull(Indent::getAppointTime)
                .lt(Indent::getAppointTime, threshold));
    }
}
