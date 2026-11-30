package com.sqx.app.consulting.practitioner.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.consulting.common.enums.AuditStatus;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerTroubleService;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerAuditBo;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerAuditInfoBo;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerAuditPageBo;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerOpsPageBo;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerOpsUpdateBo;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerShelfBo;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import com.sqx.app.consulting.practitioner.domain.entity.PractitionerTrouble;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerAuditVo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerPriceLimitVo;
import com.sqx.app.consulting.practitioner.service.PractitionerAdminService;
import com.sqx.app.consulting.practitioner.support.PractitionerPriceSupport;
import com.sqx.app.consulting.notice.support.SystemNoticePublisher;
import com.sqx.app.consulting.trouble.db.service.ITroubleService;
import com.sqx.app.consulting.trouble.domain.entity.Trouble;
import com.sqx.app.vip.common.support.PractitionerVipRankSupport;
import com.sqx.app.vip.order.support.VipSupport;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import com.sqx.system.db.service.ISysConfigService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 管理端律师入驻审核服务实现
 */
@Service
public class PractitionerAdminServiceImpl implements PractitionerAdminService {

    @Resource
    private IPractitionerService iPractitionerService;
    @Resource
    private IPractitionerTroubleService iPractitionerTroubleService;
    @Resource
    private ITroubleService iTroubleService;
    @Resource
    private ISysConfigService iSysConfigService;
    @Resource
    private SystemNoticePublisher systemNoticePublisher;
    @Resource
    private IUserService iUserService;

    @Override
    public IPage<PractitionerAuditVo> page(PractitionerAuditPageBo bo) {
        Page<Practitioner> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<Practitioner> wrapper = new QueryWrapper<>();
        // 仅展示已提交入驻的记录（排除未申请）
        wrapper.ne("audit_status", AuditStatus.NOT_APPLIED.getCode());
        if (bo.getAuditStatus() != null) {
            wrapper.eq("audit_status", bo.getAuditStatus());
        }
        if (StringUtils.isNotBlank(bo.getKeyword())) {
            String keyword = bo.getKeyword().trim();
            wrapper.and(w -> w.like("name", keyword).or().like("phone", keyword));
        }
        // 快速认证：有效律师 VIP 申请人优先，再按申请时间
        wrapper.last("ORDER BY (CASE WHEN " + PractitionerVipRankSupport.activeVipExistsSql()
                + " THEN 1 ELSE 0 END) DESC, create_time DESC");

        IPage<Practitioner> entityPage = iPractitionerService.page(page, wrapper);
        return assemblePage(entityPage);
    }

    @Override
    public PractitionerAuditVo info(PractitionerAuditInfoBo bo) {
        Practitioner practitioner = requireSubmittedPractitioner(bo.getId());
        List<String> troubleNames = loadTroubleNames(practitioner.getId());
        return toVo(practitioner, troubleNames);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(PractitionerAuditBo bo) {
        Practitioner practitioner = requireSubmittedPractitioner(bo.getId());
        if (!AuditStatus.PENDING.getCode().equals(practitioner.getAuditStatus())) {
            throw new BizException("当前状态不可审核");
        }

        Practitioner update = new Practitioner();
        update.setId(practitioner.getId());
        if (Boolean.TRUE.equals(bo.getPass())) {
            update.setAuditStatus(AuditStatus.APPROVED.getCode());
            update.setRejectReason(null);
            update.setShelfStatus(1);
        } else {
            if (StringUtils.isBlank(bo.getRejectReason())) {
                throw new BizException("拒绝原因不能为空");
            }
            update.setAuditStatus(AuditStatus.REJECTED.getCode());
            update.setRejectReason(bo.getRejectReason().trim());
        }
        iPractitionerService.updateById(update);
        if (Boolean.TRUE.equals(bo.getPass())) {
            systemNoticePublisher.notifyAuditApproved(practitioner.getUserId());
        } else {
            systemNoticePublisher.notifyAuditRejected(practitioner.getUserId(), bo.getRejectReason());
        }
    }

    @Override
    public IPage<PractitionerAuditVo> opsPage(PractitionerOpsPageBo bo) {
        Page<Practitioner> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<Practitioner> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(Practitioner::getAuditStatus, AuditStatus.NOT_APPLIED.getCode());
        Integer auditStatus = bo.getAuditStatus() != null ? bo.getAuditStatus() : AuditStatus.APPROVED.getCode();
        wrapper.eq(Practitioner::getAuditStatus, auditStatus);
        if (bo.getShelfStatus() != null) {
            wrapper.eq(Practitioner::getShelfStatus, bo.getShelfStatus());
        }
        if (StringUtils.isNotBlank(bo.getKeyword())) {
            String keyword = bo.getKeyword().trim();
            wrapper.and(w -> w.like(Practitioner::getName, keyword).or().like(Practitioner::getPhone, keyword));
        }
        wrapper.orderByDesc(Practitioner::getSortWeight).orderByDesc(Practitioner::getCreateTime);

        IPage<Practitioner> entityPage = iPractitionerService.page(page, wrapper);
        return assemblePage(entityPage);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOps(PractitionerOpsUpdateBo bo) {
        Practitioner practitioner = requireSubmittedPractitioner(bo.getId());
        Practitioner update = new Practitioner();
        update.setId(practitioner.getId());
        if (StringUtils.isNotBlank(bo.getName())) {
            update.setName(bo.getName().trim());
        }
        if (StringUtils.isNotBlank(bo.getPhone())) {
            update.setPhone(bo.getPhone().trim());
        }
        if (StringUtils.isNotBlank(bo.getAvatar())) {
            update.setAvatar(bo.getAvatar());
        }
        if (bo.getIntroduction() != null) {
            update.setIntroduction(bo.getIntroduction());
        }
        if (bo.getSex() != null) {
            update.setSex(bo.getSex());
        }
        if (StringUtils.isNotBlank(bo.getIdCardNumber())) {
            update.setIdCard(bo.getIdCardNumber().trim());
        }
        if (StringUtils.isNotBlank(bo.getIdCardFrontUrl())) {
            update.setIdCardFrontUrl(bo.getIdCardFrontUrl());
        }
        if (StringUtils.isNotBlank(bo.getIdCardBackUrl())) {
            update.setIdCardBackUrl(bo.getIdCardBackUrl());
        }
        if (bo.getGraphicPrice() != null) {
            update.setGraphicPrice(requireQuotedPrice(bo.getGraphicPrice(), true));
        }
        if (bo.getPhonePrice() != null) {
            update.setPhonePrice(requireQuotedPrice(bo.getPhonePrice(), false));
        }
        if (bo.getTitleNames() != null) {
            update.setTitles(String.join("、", bo.getTitleNames()));
        }
        if (bo.getTitleCodes() != null) {
            update.setTitleCodes(com.alibaba.fastjson.JSON.toJSONString(bo.getTitleCodes()));
        }
        if (bo.getCertificateUrls() != null) {
            update.setCertificateUrls(com.alibaba.fastjson.JSON.toJSONString(bo.getCertificateUrls()));
        }
        if (bo.getShelfStatus() != null) {
            update.setShelfStatus(bo.getShelfStatus());
        }
        if (bo.getSortWeight() != null) {
            update.setSortWeight(bo.getSortWeight());
        }
        if (bo.getWorkYears() != null) {
            update.setWorkYears(bo.getWorkYears());
        }
        if (StringUtils.isNotBlank(bo.getCityCode())) {
            update.setCityCode(bo.getCityCode().trim());
        }
        if (StringUtils.isNotBlank(bo.getCityName())) {
            update.setCityName(bo.getCityName().trim());
        }
        iPractitionerService.updateById(update);
        if (Objects.equals(bo.getShelfStatus(), 0)) {
            systemNoticePublisher.notifyPractitionerFrozen(practitioner.getUserId(), "平台下架限制接单");
        }

        if (bo.getTroubleIds() != null) {
            iPractitionerTroubleService.remove(new QueryWrapper<PractitionerTrouble>().lambda()
                    .eq(PractitionerTrouble::getPractitionerId, practitioner.getId()));
            if (CollectionUtils.isNotEmpty(bo.getTroubleIds())) {
                for (Long troubleId : bo.getTroubleIds()) {
                    PractitionerTrouble relation = new PractitionerTrouble();
                    relation.setPractitionerId(practitioner.getId());
                    relation.setTroubleId(troubleId);
                    iPractitionerTroubleService.save(relation);
                }
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateShelf(PractitionerShelfBo bo) {
        requireSubmittedPractitioner(bo.getId());
        if (bo.getShelfStatus() != 0 && bo.getShelfStatus() != 1) {
            throw new BizException("上架状态无效");
        }
        Practitioner update = new Practitioner();
        update.setId(bo.getId());
        update.setShelfStatus(bo.getShelfStatus());
        iPractitionerService.updateById(update);
        if (Objects.equals(bo.getShelfStatus(), 0)) {
            Practitioner practitioner = iPractitionerService.getById(bo.getId());
            if (practitioner != null) {
                systemNoticePublisher.notifyPractitionerFrozen(practitioner.getUserId(), "平台下架限制接单");
            }
        }
    }

    private IPage<PractitionerAuditVo> assemblePage(IPage<Practitioner> entityPage) {
        List<PractitionerAuditVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(entityPage.getRecords())) {
            Map<Long, List<String>> troubleNameMap = loadTroubleNameMap(entityPage.getRecords());
            Map<Long, Boolean> vipMap = loadPractitionerVipMap(entityPage.getRecords());
            for (Practitioner practitioner : entityPage.getRecords()) {
                voList.add(toVo(practitioner, troubleNameMap.get(practitioner.getId()),
                        vipMap.get(practitioner.getUserId())));
            }
        }
        return PageUtil.copyPage(entityPage, voList);
    }

    private Practitioner requireSubmittedPractitioner(Long id) {
        Practitioner practitioner = iPractitionerService.getById(id);
        if (practitioner == null || AuditStatus.NOT_APPLIED.getCode().equals(practitioner.getAuditStatus())) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return practitioner;
    }

    private BigDecimal requireQuotedPrice(BigDecimal value, boolean graphic) {
        PractitionerPriceLimitVo limit = PractitionerPriceSupport.load(iSysConfigService);
        if (graphic) {
            return PractitionerPriceSupport.requireQuoted(
                    value, limit.getGraphicPriceMin(), limit.getGraphicPriceMax(), "图文咨询价格");
        }
        return PractitionerPriceSupport.requireQuoted(
                value, limit.getPhonePriceMin(), limit.getPhonePriceMax(), "电话咨询价格");
    }

    private PractitionerAuditVo toVo(Practitioner practitioner, List<String> troubleNames) {
        Boolean vip = null;
        if (practitioner.getUserId() != null) {
            UserEntity user = iUserService.getById(practitioner.getUserId());
            vip = VipSupport.isActivePractitionerVip(user);
        }
        return toVo(practitioner, troubleNames, vip);
    }

    private PractitionerAuditVo toVo(Practitioner practitioner, List<String> troubleNames, Boolean practitionerIsVip) {
        PractitionerAuditVo vo = new PractitionerAuditVo();
        BeanUtils.copyProperties(practitioner, vo);
        vo.setIdCardNumber(practitioner.getIdCard());
        vo.setTroubleNames(troubleNames == null ? Collections.emptyList() : troubleNames);
        vo.setTroubleIds(loadTroubleIds(practitioner.getId()));
        vo.setTitleCodeList(parseStringList(practitioner.getTitleCodes()));
        vo.setTitleNameList(splitTitles(practitioner.getTitles()));
        vo.setCertificateUrlList(parseStringList(practitioner.getCertificateUrls()));
        vo.setPractitionerIsVip(Boolean.TRUE.equals(practitionerIsVip));
        return vo;
    }

    private List<Long> loadTroubleIds(Long practitionerId) {
        List<PractitionerTrouble> relations = iPractitionerTroubleService.list(
                new QueryWrapper<PractitionerTrouble>().lambda().eq(PractitionerTrouble::getPractitionerId, practitionerId));
        if (CollectionUtils.isEmpty(relations)) {
            return Collections.emptyList();
        }
        return relations.stream().map(PractitionerTrouble::getTroubleId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
    }

    private List<String> parseStringList(String json) {
        if (StringUtils.isBlank(json)) {
            return Collections.emptyList();
        }
        try {
            List<String> list = com.alibaba.fastjson.JSON.parseArray(json, String.class);
            return list != null ? list : Collections.emptyList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private List<String> splitTitles(String titles) {
        if (StringUtils.isBlank(titles)) {
            return Collections.emptyList();
        }
        String[] parts = titles.split("、|,|，");
        List<String> list = new ArrayList<>();
        for (String part : parts) {
            if (StringUtils.isNotBlank(part)) {
                list.add(part.trim());
            }
        }
        return list;
    }

    private Map<Long, Boolean> loadPractitionerVipMap(List<Practitioner> practitioners) {
        List<Long> userIds = practitioners.stream()
                .map(Practitioner::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        Map<Long, Boolean> vipMap = new HashMap<>();
        List<UserEntity> users = iUserService.listByIds(userIds);
        if (CollectionUtils.isEmpty(users)) {
            return vipMap;
        }
        for (UserEntity user : users) {
            vipMap.put(user.getUserId(), VipSupport.isActivePractitionerVip(user));
        }
        return vipMap;
    }

    private Map<Long, List<String>> loadTroubleNameMap(List<Practitioner> practitioners) {
        List<Long> practitionerIds = practitioners.stream()
                .map(Practitioner::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(practitionerIds)) {
            return Collections.emptyMap();
        }
        List<PractitionerTrouble> relations = iPractitionerTroubleService.list(
                new QueryWrapper<PractitionerTrouble>().lambda().in(PractitionerTrouble::getPractitionerId, practitionerIds));
        if (CollectionUtils.isEmpty(relations)) {
            return Collections.emptyMap();
        }
        List<Long> troubleIds = relations.stream().map(PractitionerTrouble::getTroubleId).distinct().collect(Collectors.toList());
        Map<Long, String> troubleNameById = iTroubleService.listByIds(troubleIds).stream()
                .collect(Collectors.toMap(Trouble::getId, Trouble::getName, (a, b) -> a));
        return relations.stream().collect(Collectors.groupingBy(
                PractitionerTrouble::getPractitionerId,
                Collectors.mapping(r -> troubleNameById.getOrDefault(r.getTroubleId(), ""), Collectors.toList())
        ));
    }

    private List<String> loadTroubleNames(Long practitionerId) {
        List<PractitionerTrouble> relations = iPractitionerTroubleService.list(
                new QueryWrapper<PractitionerTrouble>().lambda().eq(PractitionerTrouble::getPractitionerId, practitionerId));
        if (CollectionUtils.isEmpty(relations)) {
            return Collections.emptyList();
        }
        List<Long> troubleIds = relations.stream().map(PractitionerTrouble::getTroubleId).collect(Collectors.toList());
        return iTroubleService.listByIds(troubleIds).stream().map(Trouble::getName).collect(Collectors.toList());
    }
}
