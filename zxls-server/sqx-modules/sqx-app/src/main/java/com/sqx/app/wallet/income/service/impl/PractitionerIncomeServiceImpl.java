package com.sqx.app.wallet.income.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.consulting.common.enums.AuditStatus;
import com.sqx.app.consulting.common.enums.ConsultType;
import com.sqx.app.consulting.common.enums.ConsultingBizError;
import com.sqx.app.consulting.consultingProfile.db.service.IConsultingProfileService;
import com.sqx.app.consulting.consultingProfile.domain.entity.ConsultingProfile;
import com.sqx.app.consulting.indent.db.service.IIndentService;
import com.sqx.app.consulting.indent.domain.entity.Indent;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import com.sqx.app.utils.DateUtil;
import com.sqx.app.utils.model.StartAndEndTime;
import com.sqx.app.wallet.constants.WalletConstant;
import com.sqx.app.wallet.income.domain.bo.PractitionerIncomePageBo;
import com.sqx.app.wallet.income.domain.vo.PractitionerIncomeVo;
import com.sqx.app.wallet.income.service.PractitionerIncomeService;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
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
 * 律师明细（收益/消费/提现等，按 detail_role 隔离）
 */
@Service
public class PractitionerIncomeServiceImpl implements PractitionerIncomeService {

    @Resource
    private IPractitionerService iPractitionerService;
    @Resource
    private IUserWalletTransactionService iUserWalletTransactionService;
    @Resource
    private IIndentService iIndentService;
    @Resource
    private IConsultingProfileService iConsultingProfileService;
    @Resource
    private IUserService iUserService;

    @Override
    public IPage<PractitionerIncomeVo> page(PractitionerIncomePageBo bo, Long userId) {
        Practitioner practitioner = requireApprovedPractitioner(userId);
        applyYesterdayRangeIfNeeded(bo);
        Page<UserWalletTransaction> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        IPage<UserWalletTransaction> txPage = iUserWalletTransactionService.page(page,
                new LambdaQueryWrapper<UserWalletTransaction>()
                        .eq(UserWalletTransaction::getUserId, practitioner.getUserId())
                        .eq(UserWalletTransaction::getDetailRole, WalletConstant.DETAIL_ROLE_PRACTITIONER)
                        .eq(bo.getDirection() != null, UserWalletTransaction::getDirection, bo.getDirection())
                        .eq(bo.getStatus() != null, UserWalletTransaction::getStatus, bo.getStatus())
                        .ge(bo.getCreateTimeStart() != null, UserWalletTransaction::getCreateTime, bo.getCreateTimeStart())
                        .lt(bo.getCreateTimeEnd() != null, UserWalletTransaction::getCreateTime, bo.getCreateTimeEnd())
                        .orderByDesc(UserWalletTransaction::getCreateTime));
        List<PractitionerIncomeVo> records = assembleVos(txPage.getRecords());
        return PageUtil.copyPage(txPage, records);
    }

    /**
     * range=yesterday：与工作台「昨日收益」同一日界（Asia/Shanghai 昨天一整天），
     * 并默认只取已完成收入流水，保证列表与首页统计口径一致。
     */
    private void applyYesterdayRangeIfNeeded(PractitionerIncomePageBo bo) {
        if (bo == null || !"yesterday".equalsIgnoreCase(StringUtils.trimToEmpty(bo.getRange()))) {
            return;
        }
        StartAndEndTime yesterday = DateUtil.yesterdayHalfOpen();
        bo.setCreateTimeStart(yesterday.getStartTime());
        bo.setCreateTimeEnd(yesterday.getEndTime());
        if (bo.getDirection() == null) {
            bo.setDirection(WalletConstant.DIRECTION_IN);
        }
        if (bo.getStatus() == null) {
            bo.setStatus(WalletConstant.TX_STATUS_DONE);
        }
    }

    private List<PractitionerIncomeVo> assembleVos(List<UserWalletTransaction> transactions) {
        if (CollectionUtils.isEmpty(transactions)) {
            return Collections.emptyList();
        }
        List<Long> orderIds = transactions.stream()
                .filter(tx -> Objects.equals(tx.getBizType(), WalletConstant.BIZ_TYPE_ORDER)
                        && Objects.equals(tx.getDirection(), WalletConstant.DIRECTION_IN))
                .map(UserWalletTransaction::getBizId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, Indent> indentMap = CollectionUtils.isEmpty(orderIds)
                ? Collections.emptyMap()
                : iIndentService.listByIds(orderIds).stream()
                .collect(Collectors.toMap(Indent::getId, item -> item, (a, b) -> a));

        List<Long> profileIds = indentMap.values().stream()
                .map(Indent::getProfileId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, ConsultingProfile> profileMap = CollectionUtils.isEmpty(profileIds)
                ? Collections.emptyMap()
                : iConsultingProfileService.listByIds(profileIds).stream()
                .collect(Collectors.toMap(ConsultingProfile::getId, item -> item, (a, b) -> a));

        List<Long> userIds = indentMap.values().stream()
                .map(Indent::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, UserEntity> userMap = CollectionUtils.isEmpty(userIds)
                ? Collections.emptyMap()
                : iUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, item -> item, (a, b) -> a));

        List<PractitionerIncomeVo> result = new ArrayList<>(transactions.size());
        for (UserWalletTransaction tx : transactions) {
            PractitionerIncomeVo vo = new PractitionerIncomeVo();
            vo.setAmount(tx.getAmount());
            vo.setDate(tx.getCreateTime());
            vo.setDirection(tx.getDirection());
                vo.setTitle(StringUtils.defaultIfBlank(tx.getTitle(), "资金变动"));
            vo.setOrderId(tx.getBizId());

            boolean orderIncome = Objects.equals(tx.getBizType(), WalletConstant.BIZ_TYPE_ORDER)
                    && Objects.equals(tx.getDirection(), WalletConstant.DIRECTION_IN);
            if (orderIncome) {
                Indent indent = indentMap.get(tx.getBizId());
                if (indent != null) {
                    ConsultType consultType = ConsultType.fromCode(indent.getConsultType());
                    vo.setConsultTypeText(consultType != null ? consultType.getDesc() : "咨询");
                    ConsultingProfile profile = profileMap.get(indent.getProfileId());
                    if (profile != null) {
                        vo.setName(profile.getName());
                        vo.setSex(resolveSexText(profile.getSex()));
                        vo.setAge(profile.getAge());
                    }
                    UserEntity user = userMap.get(indent.getUserId());
                    if (user != null) {
                        vo.setAvatar(user.getAvatar());
                        if (vo.getName() == null) {
                            vo.setName(user.getUserName());
                        }
                    }
                }
                if (vo.getName() == null) {
                    vo.setName("委托人");
                }
                if (vo.getSex() == null) {
                    vo.setSex("-");
                }
                if (vo.getConsultTypeText() == null) {
                    vo.setConsultTypeText("咨询收益");
                }
            } else {
                vo.setName(vo.getTitle());
                vo.setConsultTypeText(vo.getTitle());
                vo.setSex("-");
                vo.setAvatar("/static/logo.png");
            }
            result.add(vo);
        }
        return result;
    }

    private String resolveSexText(Integer sex) {
        if (sex == null) {
            return "-";
        }
        if (sex == 1) {
            return "男";
        }
        if (sex == 2) {
            return "女";
        }
        return "未知";
    }

    private Practitioner requireApprovedPractitioner(Long userId) {
        Practitioner practitioner = iPractitionerService.getOne(new LambdaQueryWrapper<Practitioner>()
                .eq(Practitioner::getUserId, userId)
                .last("LIMIT 1"));
        if (practitioner == null || !AuditStatus.APPROVED.getCode().equals(practitioner.getAuditStatus())) {
            throw new BizException(ConsultingBizError.NOT_CERTIFIED_PRACTITIONER);
        }
        return practitioner;
    }
}
