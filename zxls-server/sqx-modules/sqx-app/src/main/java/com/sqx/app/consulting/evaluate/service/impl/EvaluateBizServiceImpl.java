package com.sqx.app.consulting.evaluate.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.consulting.common.enums.AuditStatus;
import com.sqx.app.consulting.common.enums.ConsultingBizError;
import com.sqx.app.consulting.common.enums.OrderStatus;
import com.sqx.app.consulting.common.state.OrderStatusTransition;
import com.sqx.app.consulting.common.support.UserNameMaskUtil;
import com.sqx.app.consulting.evaluate.db.service.IEvaluateService;
import com.sqx.app.consulting.evaluate.domain.bo.AddEvaluateBo;
import com.sqx.app.consulting.evaluate.domain.bo.PagePractitionerCommentBo;
import com.sqx.app.consulting.evaluate.domain.bo.PractitionerCommentPageBo;
import com.sqx.app.consulting.evaluate.domain.entity.Evaluate;
import com.sqx.app.consulting.evaluate.domain.vo.DictItemVo;
import com.sqx.app.consulting.evaluate.domain.vo.EvaluateCommentVo;
import com.sqx.app.consulting.evaluate.service.EvaluateBizService;
import com.sqx.app.consulting.evaluate.support.EvaluateTagDictProvider;
import com.sqx.app.consulting.indent.db.service.IIndentService;
import com.sqx.app.consulting.indent.domain.entity.Indent;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import com.sqx.app.utils.DateUtil;
import com.sqx.app.utils.model.StartAndEndTime;
import com.sqx.app.wallet.settlement.service.WalletSettlementService;
import com.sqx.app.referral.commission.service.ReferralSettleService;
import com.sqx.app.consulting.notice.support.SystemNoticePublisher;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import com.sqx.system.db.entity.SysDictEntity;
import com.sqx.system.db.service.ISysDictService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 评价业务实现（§4.5）
 */
@Service
public class EvaluateBizServiceImpl implements EvaluateBizService {

    private static final int MIN_STAR = 1;
    private static final int MAX_STAR = 5;
    private static final int GOOD_STAR_THRESHOLD = 4;

    @Resource
    private IEvaluateService iEvaluateService;
    @Resource
    private IIndentService iIndentService;
    @Resource
    private IPractitionerService iPractitionerService;
    @Resource
    private IUserService iUserService;
    @Resource
    private WalletSettlementService walletSettlementService;
    @Resource
    private ReferralSettleService referralSettleService;
    @Resource
    private ISysDictService iSysDictService;
    @Resource
    private SystemNoticePublisher systemNoticePublisher;

    @Override
    public IPage<EvaluateCommentVo> pagePractitionerComment(PagePractitionerCommentBo bo) {
        Page<Evaluate> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        IPage<Evaluate> entityPage = iEvaluateService.page(page, new QueryWrapper<Evaluate>().lambda()
                .eq(Evaluate::getPractitionerId, bo.getPractitionerId())
                .orderByDesc(Evaluate::getCreateTime));
        return PageUtil.copyPage(entityPage, assembleCommentVos(entityPage.getRecords()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addEvaluate(AddEvaluateBo bo, Long userId) {
        Indent indent = loadOwnedPendingEvaluateOrder(bo, userId);

        long exists = iEvaluateService.count(new QueryWrapper<Evaluate>().lambda()
                .eq(Evaluate::getOrderId, indent.getId()));
        if (exists > 0) {
            throw new BizException(ConsultingBizError.DUPLICATE_EVALUATE);
        }

        Integer star = resolveStar(bo);
        validateStar(star);
        String content = resolveContent(bo);
        if (StringUtils.isBlank(content)) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }

        Evaluate evaluate = new Evaluate();
        evaluate.setOrderId(indent.getId());
        evaluate.setUserId(userId);
        evaluate.setPractitionerId(indent.getPractitionerId());
        evaluate.setStar(star);
        evaluate.setTags(resolveTags(bo));
        evaluate.setContent(content.trim());
        evaluate.setConsultType(indent.getConsultType());
        iEvaluateService.save(evaluate);
        systemNoticePublisher.notifyEvaluateReceived(indent);

        if (!OrderStatusTransition.canTransit(indent.getOrderStatus(), OrderStatus.COMPLETED.getCode())) {
            throw new BizException(ConsultingBizError.ORDER_STATUS_NOT_ALLOWED);
        }
        Indent updateIndent = new Indent();
        updateIndent.setId(indent.getId());
        updateIndent.setOrderStatus(OrderStatus.COMPLETED.getCode());
        iIndentService.updateById(updateIndent);
        systemNoticePublisher.notifyOrderDone(indent);

        refreshPractitionerScore(indent.getPractitionerId());
        walletSettlementService.settleAfterEvaluate(indent);
        referralSettleService.settleIndent(indent.getUserId(), indent.getId(), indent.getPayAmount(), indent.getOrderNo());
    }

    @Override
    public List<DictItemVo> selectDictList(String type) {
        if (StringUtils.isBlank(type)) {
            return Collections.emptyList();
        }
        // 优先读 sys_dict（运营可在管理端维护），无数据时回退内置评价标签
        List<SysDictEntity> dictRows = iSysDictService.list(new LambdaQueryWrapper<SysDictEntity>()
                .eq(SysDictEntity::getType, type.trim())
                .orderByAsc(SysDictEntity::getOrderNum)
                .orderByAsc(SysDictEntity::getId));
        if (CollectionUtils.isNotEmpty(dictRows)) {
            return dictRows.stream().map(row -> {
                DictItemVo vo = new DictItemVo();
                String label = StringUtils.defaultIfBlank(row.getValue(), row.getName());
                vo.setValue(label);
                vo.setDictLabel(label);
                vo.setDictValue(StringUtils.defaultIfBlank(row.getCode(), label));
                return vo;
            }).collect(Collectors.toList());
        }
        return EvaluateTagDictProvider.listByType(type);
    }

    @Override
    public IPage<EvaluateCommentVo> practitionerCommentPage(PractitionerCommentPageBo bo, Long userId) {
        Practitioner practitioner = requireApprovedPractitioner(userId);
        applyYesterdayRangeIfNeeded(bo);
        Page<Evaluate> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<Evaluate> wrapper = new QueryWrapper<Evaluate>().lambda()
                .eq(Evaluate::getPractitionerId, practitioner.getId())
                .ge(bo.getCreateTimeStart() != null, Evaluate::getCreateTime, bo.getCreateTimeStart())
                .lt(bo.getCreateTimeEnd() != null, Evaluate::getCreateTime, bo.getCreateTimeEnd())
                .orderByDesc(Evaluate::getCreateTime);
        applyStarFilter(wrapper, bo.getFilter());
        IPage<Evaluate> entityPage = iEvaluateService.page(page, wrapper);
        return PageUtil.copyPage(entityPage, assembleCommentVos(entityPage.getRecords()));
    }

    /**
     * range=yesterday：与工作台「昨日评价」同一日界（Asia/Shanghai 昨天一整天）
     */
    private void applyYesterdayRangeIfNeeded(PractitionerCommentPageBo bo) {
        if (bo == null || !"yesterday".equalsIgnoreCase(StringUtils.trimToEmpty(bo.getRange()))) {
            return;
        }
        StartAndEndTime yesterday = DateUtil.yesterdayHalfOpen();
        bo.setCreateTimeStart(yesterday.getStartTime());
        bo.setCreateTimeEnd(yesterday.getEndTime());
    }

    private void applyStarFilter(LambdaQueryWrapper<Evaluate> wrapper, String filter) {
        if (StringUtils.isBlank(filter) || "all".equalsIgnoreCase(filter)) {
            return;
        }
        if ("good".equalsIgnoreCase(filter)) {
            wrapper.ge(Evaluate::getStar, GOOD_STAR_THRESHOLD);
            return;
        }
        if ("bad".equalsIgnoreCase(filter)) {
            wrapper.le(Evaluate::getStar, GOOD_STAR_THRESHOLD - 1);
        }
    }

    private Indent loadOwnedPendingEvaluateOrder(AddEvaluateBo bo, Long userId) {
        Indent indent = resolveOrder(bo);
        if (indent == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (!Objects.equals(indent.getUserId(), userId)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (!OrderStatus.PENDING_EVALUATE.getCode().equals(indent.getOrderStatus())) {
            throw new BizException(ConsultingBizError.ORDER_STATUS_NOT_ALLOWED);
        }
        return indent;
    }

    private Indent resolveOrder(AddEvaluateBo bo) {
        if (bo.getIndentId() != null) {
            return iIndentService.getById(bo.getIndentId());
        }
        if (bo.getOrderId() != null) {
            return iIndentService.getById(bo.getOrderId());
        }
        if (StringUtils.isNotBlank(bo.getIndentNumber())) {
            String raw = bo.getIndentNumber().trim();
            if (StringUtils.isNumeric(raw)) {
                return iIndentService.getById(Long.valueOf(raw));
            }
            return iIndentService.getOne(new QueryWrapper<Indent>().lambda()
                    .eq(Indent::getOrderNo, raw)
                    .last("LIMIT 1"));
        }
        return null;
    }

    private Integer resolveStar(AddEvaluateBo bo) {
        if (bo.getSatisfactionFlag() != null) {
            return bo.getSatisfactionFlag();
        }
        return bo.getStar();
    }

    private void validateStar(Integer star) {
        if (star == null || star < MIN_STAR || star > MAX_STAR) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
    }

    private String resolveContent(AddEvaluateBo bo) {
        if (StringUtils.isNotBlank(bo.getEvaluateMessage())) {
            return bo.getEvaluateMessage();
        }
        return bo.getContent();
    }

    private String resolveTags(AddEvaluateBo bo) {
        if (StringUtils.isNotBlank(bo.getEvaluateTags())) {
            return bo.getEvaluateTags();
        }
        if (StringUtils.isNotBlank(bo.getTags())) {
            return bo.getTags();
        }
        return bo.getTagCodes();
    }

    private void refreshPractitionerScore(Long practitionerId) {
        List<Evaluate> evaluates = iEvaluateService.list(new QueryWrapper<Evaluate>().lambda()
                .eq(Evaluate::getPractitionerId, practitionerId)
                .select(Evaluate::getStar));
        if (CollectionUtils.isEmpty(evaluates)) {
            return;
        }
        double avg = evaluates.stream()
                .map(Evaluate::getStar)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0);
        BigDecimal score = BigDecimal.valueOf(avg).setScale(1, RoundingMode.HALF_UP);
        Practitioner update = new Practitioner();
        update.setId(practitionerId);
        update.setScore(score);
        iPractitionerService.updateById(update);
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

    private List<EvaluateCommentVo> assembleCommentVos(List<Evaluate> evaluates) {
        if (CollectionUtils.isEmpty(evaluates)) {
            return Collections.emptyList();
        }
        List<Long> userIds = evaluates.stream()
                .map(Evaluate::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, UserEntity> userMap = CollectionUtils.isEmpty(userIds)
                ? Collections.emptyMap()
                : iUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, item -> item, (a, b) -> a));

        List<EvaluateCommentVo> result = new ArrayList<>(evaluates.size());
        for (Evaluate evaluate : evaluates) {
            EvaluateCommentVo vo = new EvaluateCommentVo();
            vo.setId(evaluate.getId());
            vo.setStar(evaluate.getStar());
            vo.setSatisfactionFlag(evaluate.getStar());
            vo.setTags(evaluate.getTags());
            vo.setContent(evaluate.getContent());
            vo.setConsultType(evaluate.getConsultType());
            vo.setCreateTime(evaluate.getCreateTime());

            UserEntity user = userMap.get(evaluate.getUserId());
            if (user != null) {
                vo.setUserAvatar(user.getAvatar());
                vo.setUserName(UserNameMaskUtil.mask(user.getUserName(), user.getPhone()));
                vo.setIsVip(user.getIsVip() != null && user.getIsVip() == 1);
            }
            result.add(vo);
        }
        return result;
    }
}
