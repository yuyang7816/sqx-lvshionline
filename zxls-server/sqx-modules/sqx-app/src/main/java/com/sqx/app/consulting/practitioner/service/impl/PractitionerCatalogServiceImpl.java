package com.sqx.app.consulting.practitioner.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.consulting.common.enums.AuditStatus;
import com.sqx.app.consulting.follow.db.service.IUserFollowService;
import com.sqx.app.consulting.follow.domain.entity.UserFollow;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerTroubleService;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerListBo;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import com.sqx.app.consulting.practitioner.domain.entity.PractitionerTrouble;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerListVo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerTroubleTagVo;
import com.sqx.app.consulting.practitioner.service.PractitionerCatalogService;
import com.sqx.app.consulting.trouble.db.service.ITroubleService;
import com.sqx.app.consulting.trouble.domain.entity.Trouble;
import com.sqx.app.consulting.trouble.service.TroubleCatalogService;
import com.sqx.app.vip.common.support.PractitionerVipRankSupport;
import com.sqx.app.vip.order.support.VipSupport;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 律师目录服务实现
 */
@Service
public class PractitionerCatalogServiceImpl implements PractitionerCatalogService {

    @Resource
    private IPractitionerService iPractitionerService;
    @Resource
    private IPractitionerTroubleService iPractitionerTroubleService;
    @Resource
    private ITroubleService iTroubleService;
    @Resource
    private TroubleCatalogService troubleCatalogService;
    @Resource
    private IUserService iUserService;
    @Resource
    private IUserFollowService iUserFollowService;

    @Override
    public IPage<PractitionerListVo> listByTroubleType(PractitionerListBo bo, Long userId) {
        Page<Practitioner> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        QueryWrapper<Practitioner> queryWrapper = buildQueryWrapper(bo);
        IPage<Practitioner> entityPage = iPractitionerService.page(page, queryWrapper);
        List<PractitionerListVo> voList = assembleVoList(entityPage.getRecords(), userId);
        return PageUtil.copyPage(entityPage, voList);
    }

    private QueryWrapper<Practitioner> buildQueryWrapper(PractitionerListBo bo) {
        QueryWrapper<Practitioner> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(Practitioner::getAuditStatus, AuditStatus.APPROVED.getCode())
                .and(w -> w.eq(Practitioner::getShelfStatus, 1).or().isNull(Practitioner::getShelfStatus));

        if (StringUtils.isNotBlank(bo.getKeyword())) {
            String keyword = bo.getKeyword().trim();
            queryWrapper.and(wrapper -> wrapper.like("name", keyword).or().like("titles", keyword));
        }

        if (CollectionUtils.isNotEmpty(bo.getTroubleIds())) {
            Set<Long> expanded = troubleCatalogService.expandTroubleIds(bo.getTroubleIds());
            String troubleIdSql = expanded.stream()
                    .filter(Objects::nonNull)
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));
            if (StringUtils.isNotBlank(troubleIdSql)) {
                queryWrapper.inSql("id",
                        "SELECT DISTINCT practitioner_id FROM practitioner_trouble WHERE trouble_id IN (" + troubleIdSql + ")");
            }
        }

        // 城市筛选：按律师入驻城市与首页选城关联
        if (StringUtils.isNotBlank(bo.getCityCode())) {
            queryWrapper.lambda().eq(Practitioner::getCityCode, bo.getCityCode().trim());
        } else if (StringUtils.isNotBlank(bo.getCityName())) {
            queryWrapper.lambda().eq(Practitioner::getCityName, bo.getCityName().trim());
        }
        applySort(queryWrapper, bo.getSortBy(), bo.getSortOrder());
        return queryWrapper;
    }

    /**
     * 方案 B：仅「综合推荐」(default/blank) 落地律师 VIP 两项权益；
     * 价格/评价/服务次数等显式排序不插队。
     * 与法律分类筛选正交：有 troubleIds 时先按法律分类过滤，再在结果集内按下列规则排序。
     * <ul>
     *   <li>优先推荐：有效 VIP 整组前置</li>
     *   <li>影响力加速：有效 VIP 曝光权重 = sort_weight + {@link PractitionerVipRankSupport#EXPOSURE_BOOST}</li>
     * </ul>
     */
    private void applySort(QueryWrapper<Practitioner> queryWrapper, String sortBy, String sortOrder) {
        boolean asc = "asc".equalsIgnoreCase(sortOrder);
        if (StringUtils.isBlank(sortBy) || "default".equalsIgnoreCase(sortBy)) {
            queryWrapper.last(PractitionerVipRankSupport.defaultRecommendOrderBySql());
            return;
        }
        switch (sortBy.toLowerCase()) {
            case "price":
                queryWrapper.last("ORDER BY LEAST(IFNULL(graphic_price, 999999999), IFNULL(phone_price, 999999999)) "
                        + (asc ? "ASC" : "DESC"));
                break;
            case "comment":
                queryWrapper.orderBy(true, asc, "score");
                break;
            case "served":
                queryWrapper.orderBy(true, asc, "service_count");
                break;
            default:
                queryWrapper.orderByDesc("online_status").orderByDesc("id");
        }
    }

    private List<PractitionerListVo> assembleVoList(List<Practitioner> practitioners, Long userId) {
        if (CollectionUtils.isEmpty(practitioners)) {
            return new ArrayList<>();
        }
        List<Long> practitionerIds = practitioners.stream().map(Practitioner::getId).collect(Collectors.toList());
        Map<Long, List<PractitionerTroubleTagVo>> troubleTagMap = loadTroubleTags(practitionerIds);
        Map<Long, Long> followCountMap = loadFollowCountMap(practitionerIds);
        Set<Long> followedIds = loadFollowedIds(userId, practitionerIds);
        Map<Long, Boolean> vipMap = loadPractitionerVipMap(practitioners);

        List<PractitionerListVo> result = new ArrayList<>(practitioners.size());
        for (Practitioner practitioner : practitioners) {
            PractitionerListVo vo = new PractitionerListVo();
            vo.setId(practitioner.getId());
            vo.setName(practitioner.getName());
            vo.setPractitionerName(practitioner.getName());
            vo.setAvatar(practitioner.getAvatar());
            vo.setOnlineStatus(practitioner.getOnlineStatus());
            vo.setOnline(practitioner.getOnlineStatus());
            vo.setWorkYears(practitioner.getWorkYears());
            vo.setLicenseYear(practitioner.getWorkYears());
            vo.setProfessionalTitle(practitioner.getTitles());
            vo.setServiceCount(practitioner.getServiceCount());
            vo.setServed(practitioner.getServiceCount());
            vo.setIsVip(Boolean.TRUE.equals(vipMap.get(practitioner.getUserId())));

            BigDecimal minPrice = resolveMinPrice(practitioner.getGraphicPrice(), practitioner.getPhonePrice());
            vo.setMinPrice(minPrice);
            vo.setPrice(minPrice);

            BigDecimal score = practitioner.getScore();
            vo.setFinalScore(score);
            vo.setGoodRate(resolveGoodRate(score));

            List<PractitionerTroubleTagVo> tags = troubleTagMap.getOrDefault(practitioner.getId(), Collections.emptyList());
            vo.setTroubles(tags);
            vo.setPractitionerTroubles(tags);

            vo.setFollowCount(followCountMap.getOrDefault(practitioner.getId(), 0L));
            if (userId != null) {
                vo.setIsFollow(followedIds.contains(practitioner.getId()));
            }
            result.add(vo);
        }
        return result;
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

    private BigDecimal resolveMinPrice(BigDecimal graphicPrice, BigDecimal phonePrice) {
        if (graphicPrice == null && phonePrice == null) {
            return BigDecimal.ZERO;
        }
        if (graphicPrice == null) {
            return phonePrice;
        }
        if (phonePrice == null) {
            return graphicPrice;
        }
        return graphicPrice.min(phonePrice);
    }

    private BigDecimal resolveGoodRate(BigDecimal score) {
        if (score == null) {
            return BigDecimal.ZERO;
        }
        return score.multiply(BigDecimal.valueOf(20)).setScale(1, RoundingMode.HALF_UP);
    }

    private Map<Long, List<PractitionerTroubleTagVo>> loadTroubleTags(List<Long> practitionerIds) {
        List<PractitionerTrouble> relations = iPractitionerTroubleService.list(new QueryWrapper<PractitionerTrouble>().lambda()
                .in(PractitionerTrouble::getPractitionerId, practitionerIds));
        if (CollectionUtils.isEmpty(relations)) {
            return Collections.emptyMap();
        }
        Set<Long> troubleIds = relations.stream().map(PractitionerTrouble::getTroubleId).collect(Collectors.toSet());
        Map<Long, Trouble> troubleMap = iTroubleService.listByIds(troubleIds).stream()
                .collect(Collectors.toMap(Trouble::getId, item -> item, (a, b) -> a));

        Map<Long, List<PractitionerTroubleTagVo>> result = new HashMap<>();
        for (PractitionerTrouble relation : relations) {
            Trouble trouble = troubleMap.get(relation.getTroubleId());
            if (trouble == null) {
                continue;
            }
            PractitionerTroubleTagVo tag = new PractitionerTroubleTagVo();
            tag.setTroubleId(trouble.getId());
            tag.setTroubleName(trouble.getName());
            result.computeIfAbsent(relation.getPractitionerId(), key -> new ArrayList<>()).add(tag);
        }
        return result;
    }

    private Map<Long, Long> loadFollowCountMap(List<Long> practitionerIds) {
        List<UserFollow> follows = iUserFollowService.list(new QueryWrapper<UserFollow>().lambda()
                .in(UserFollow::getPractitionerId, practitionerIds));
        if (CollectionUtils.isEmpty(follows)) {
            return Collections.emptyMap();
        }
        return follows.stream().collect(Collectors.groupingBy(UserFollow::getPractitionerId, Collectors.counting()));
    }

    private Set<Long> loadFollowedIds(Long userId, List<Long> practitionerIds) {
        if (userId == null) {
            return Collections.emptySet();
        }
        List<UserFollow> userFollows = iUserFollowService.list(new QueryWrapper<UserFollow>().lambda()
                .eq(UserFollow::getUserId, userId)
                .in(UserFollow::getPractitionerId, practitionerIds));
        if (CollectionUtils.isEmpty(userFollows)) {
            return Collections.emptySet();
        }
        return userFollows.stream().map(UserFollow::getPractitionerId).collect(Collectors.toSet());
    }
}
