package com.sqx.app.consulting.coupon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.consulting.common.enums.ConsultingBizError;
import com.sqx.app.consulting.common.enums.CouponStatus;
import com.sqx.app.consulting.common.validator.ConsultingEnumValidator;
import com.sqx.app.consulting.coupon.db.service.ICouponTemplateService;
import com.sqx.app.consulting.coupon.db.service.ICouponUserService;
import com.sqx.app.consulting.coupon.domain.bo.CouponBatchGrantBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponGrantBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponTemplateInfoBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponTemplatePageBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponTemplateSaveBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponTemplateUpdateBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponUserAdminPageBo;
import com.sqx.app.consulting.coupon.domain.bo.CouponUserVoidBo;
import com.sqx.app.consulting.coupon.domain.entity.CouponTemplate;
import com.sqx.app.consulting.coupon.domain.entity.CouponUser;
import com.sqx.app.consulting.coupon.domain.vo.CouponBatchGrantVo;
import com.sqx.app.consulting.coupon.domain.vo.CouponGrantVo;
import com.sqx.app.consulting.coupon.domain.vo.CouponTemplateVo;
import com.sqx.app.consulting.coupon.domain.vo.CouponUserAdminVo;
import com.sqx.app.consulting.coupon.service.CouponAdminService;
import com.sqx.app.consulting.notice.support.SystemNoticePublisher;
import com.sqx.app.vip.order.support.VipSupport;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 管理端优惠券服务实现（§6）
 */
@Service
public class CouponAdminServiceImpl implements CouponAdminService {

    private static final int TEMPLATE_ENABLED = 1;
    private static final int DEFAULT_PER_USER_LIMIT = 1;

    @Resource
    private ICouponTemplateService iCouponTemplateService;
    @Resource
    private ICouponUserService iCouponUserService;
    @Resource
    private IUserService iUserService;
    @Resource
    private SystemNoticePublisher systemNoticePublisher;

    @Override
    public IPage<CouponTemplateVo> page(CouponTemplatePageBo bo) {
        Page<CouponTemplate> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<CouponTemplate> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(bo.getName())) {
            wrapper.like(CouponTemplate::getName, bo.getName().trim());
        }
        if (bo.getStatus() != null) {
            wrapper.eq(CouponTemplate::getStatus, bo.getStatus());
        }
        if (bo.getVipOnly() != null) {
            wrapper.eq(CouponTemplate::getVipOnly, bo.getVipOnly());
        }
        wrapper.orderByDesc(CouponTemplate::getCreateTime);

        IPage<CouponTemplate> entityPage = iCouponTemplateService.page(page, wrapper);
        List<CouponTemplateVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(entityPage.getRecords())) {
            voList = entityPage.getRecords().stream().map(this::toVo).collect(Collectors.toList());
        }
        return PageUtil.copyPage(entityPage, voList);
    }

    @Override
    public CouponTemplateVo info(CouponTemplateInfoBo bo) {
        CouponTemplate template = requireTemplate(bo.getId());
        return toVo(template);
    }

    @Override
    public void save(CouponTemplateSaveBo bo) {
        validateTemplateFields(bo.getAmount(), bo.getThreshold(), bo.getConsultType(),
                bo.getStartTime(), bo.getEndTime(), bo.getTotalStock(), bo.getPerUserLimit());
        CouponTemplate template = new CouponTemplate();
        BeanUtils.copyProperties(bo, template);
        template.setThreshold(defaultThreshold(bo.getThreshold()));
        template.setConsultType(defaultConsultType(bo.getConsultType()));
        template.setVipOnly(defaultVipOnly(bo.getVipOnly()));
        template.setPerUserLimit(defaultPerUserLimit(bo.getPerUserLimit()));
        template.setStatus(defaultStatus(bo.getStatus()));
        template.setReceivedCount(0);
        iCouponTemplateService.save(template);
    }

    @Override
    public void update(CouponTemplateUpdateBo bo) {
        CouponTemplate existing = requireTemplate(bo.getId());
        validateTemplateFields(bo.getAmount(), bo.getThreshold(), bo.getConsultType(),
                bo.getStartTime(), bo.getEndTime(), bo.getTotalStock(), bo.getPerUserLimit());
        int receivedCount = safeInt(existing.getReceivedCount());
        if (safeInt(bo.getTotalStock()) < receivedCount) {
            throw new BizException("总库存不能小于已发放数量");
        }

        CouponTemplate template = new CouponTemplate();
        BeanUtils.copyProperties(bo, template);
        template.setThreshold(defaultThreshold(bo.getThreshold()));
        template.setConsultType(defaultConsultType(bo.getConsultType()));
        template.setVipOnly(defaultVipOnly(bo.getVipOnly()));
        template.setPerUserLimit(defaultPerUserLimit(bo.getPerUserLimit()));
        template.setStatus(defaultStatus(bo.getStatus()));
        template.setReceivedCount(receivedCount);
        iCouponTemplateService.updateById(template);
    }

    @Override
    public void delete(CouponTemplateInfoBo bo) {
        CouponTemplate template = requireTemplate(bo.getId());
        if (safeInt(template.getReceivedCount()) > 0) {
            throw new BizException("已有发放记录，不可删除");
        }
        iCouponTemplateService.removeById(bo.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CouponGrantVo grant(CouponGrantBo bo) {
        CouponTemplate template = requireTemplate(bo.getTemplateId());
        UserEntity user = requireUserByPhone(bo.getPhone());
        validateGrantable(template, user.getUserId());

        CouponUser couponUser = buildCouponUserFromTemplate(template, user.getUserId());
        iCouponUserService.save(couponUser);

        template.setReceivedCount(safeInt(template.getReceivedCount()) + 1);
        iCouponTemplateService.updateById(template);
        systemNoticePublisher.notifyCouponReceived(user.getUserId(), couponUser.getName(), couponUser.getId());

        CouponGrantVo vo = new CouponGrantVo();
        vo.setCouponUserId(couponUser.getId());
        vo.setUserId(user.getUserId());
        vo.setUserName(user.getUserName());
        vo.setPhone(user.getPhone());
        vo.setCouponName(template.getName());
        return vo;
    }

    @Override
    public CouponBatchGrantVo batchGrant(CouponBatchGrantBo bo) {
        List<String> phones = resolvePhones(bo);
        if (phones.isEmpty()) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }

        CouponBatchGrantVo result = new CouponBatchGrantVo();
        for (String phone : phones) {
            try {
                CouponGrantBo grantBo = new CouponGrantBo();
                grantBo.setTemplateId(bo.getTemplateId());
                grantBo.setPhone(phone);
                grant(grantBo);
                result.setSuccessCount(result.getSuccessCount() + 1);
            } catch (Exception e) {
                result.setFailCount(result.getFailCount() + 1);
                String message = e instanceof BizException ? e.getMessage() : "发放失败";
                result.getFailDetails().add(phone + ": " + message);
            }
        }
        return result;
    }

    private List<String> resolvePhones(CouponBatchGrantBo bo) {
        Set<String> phones = new LinkedHashSet<>();
        if (CollectionUtils.isNotEmpty(bo.getPhones())) {
            for (String phone : bo.getPhones()) {
                if (StringUtils.isNotBlank(phone)) {
                    phones.add(phone.trim());
                }
            }
        }
        if (StringUtils.isNotBlank(bo.getPhonesText())) {
            for (String part : bo.getPhonesText().split("[,;\\s\\n\\r]+")) {
                if (StringUtils.isNotBlank(part)) {
                    phones.add(part.trim());
                }
            }
        }
        return new ArrayList<>(phones);
    }

    @Override
    public IPage<CouponUserAdminVo> userCouponPage(CouponUserAdminPageBo bo) {
        Page<CouponUser> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<CouponUser> wrapper = new LambdaQueryWrapper<>();
        if (bo.getUserId() != null) {
            wrapper.eq(CouponUser::getUserId, bo.getUserId());
        }
        if (bo.getTemplateId() != null) {
            wrapper.eq(CouponUser::getTemplateId, bo.getTemplateId());
        }
        if (bo.getStatus() != null) {
            wrapper.eq(CouponUser::getStatus, bo.getStatus());
        }
        if (StringUtils.isNotBlank(bo.getPhone())) {
            UserEntity user = iUserService.getOne(new LambdaQueryWrapper<UserEntity>()
                    .eq(UserEntity::getPhone, bo.getPhone().trim())
                    .last("LIMIT 1"));
            if (user == null) {
                return PageUtil.copyPage(page, new ArrayList<>());
            }
            wrapper.eq(CouponUser::getUserId, user.getUserId());
        }
        wrapper.orderByDesc(CouponUser::getId);
        IPage<CouponUser> entityPage = iCouponUserService.page(page, wrapper);
        List<Long> userIds = entityPage.getRecords().stream()
                .map(CouponUser::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        java.util.Map<Long, UserEntity> userMap = userIds.isEmpty()
                ? java.util.Collections.emptyMap()
                : iUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u, (a, b) -> a));
        List<CouponUserAdminVo> vos = new ArrayList<>();
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        for (CouponUser cu : entityPage.getRecords()) {
            CouponUserAdminVo vo = new CouponUserAdminVo();
            vo.setId(cu.getId());
            vo.setUserId(cu.getUserId());
            vo.setTemplateId(cu.getTemplateId());
            vo.setName(cu.getName());
            Integer status = cu.getStatus();
            if (Objects.equals(status, CouponStatus.UNUSED.getCode())
                    && cu.getExpireTime() != null && !cu.getExpireTime().isAfter(now)) {
                status = CouponStatus.EXPIRED.getCode();
            }
            vo.setStatus(status);
            vo.setLockedOrderId(cu.getLockedOrderId());
            vo.setAmount(cu.getAmount());
            vo.setThreshold(cu.getThreshold());
            vo.setConsultType(cu.getConsultType());
            vo.setVipOnly(safeInt(cu.getVipOnly()));
            vo.setStartTime(cu.getStartTime());
            vo.setExpireTime(cu.getExpireTime());
            vo.setCreateTime(cu.getCreateTime());
            UserEntity user = userMap.get(cu.getUserId());
            if (user != null) {
                vo.setPhone(user.getPhone());
                vo.setUserName(user.getUserName());
            }
            vos.add(vo);
        }
        return PageUtil.copyPage(entityPage, vos);
    }

    @Override
    public void voidUserCoupon(CouponUserVoidBo bo) {
        CouponUser coupon = iCouponUserService.getById(bo.getId());
        if (coupon == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        if (Objects.equals(coupon.getStatus(), CouponStatus.USED.getCode())) {
            throw new BizException("已使用的优惠券不可作废");
        }
        if (Objects.equals(coupon.getStatus(), CouponStatus.VOIDED.getCode())) {
            return;
        }
        CouponUser update = new CouponUser();
        update.setId(coupon.getId());
        update.setStatus(CouponStatus.VOIDED.getCode());
        update.setLockedOrderId(null);
        if (StringUtils.isNotBlank(bo.getRemark())) {
            String prefix = "【管理端作废】" + bo.getRemark().trim();
            String desc = StringUtils.defaultString(coupon.getDescription());
            update.setDescription(StringUtils.isBlank(desc) ? prefix : desc + " " + prefix);
        }
        iCouponUserService.updateById(update);
        systemNoticePublisher.notifyCouponVoided(
                coupon.getUserId(),
                coupon.getName(),
                bo.getRemark(),
                coupon.getId());
    }

    private CouponTemplate requireTemplate(Long id) {
        CouponTemplate template = iCouponTemplateService.getById(id);
        if (template == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return template;
    }

    private UserEntity requireUserByPhone(String phone) {
        if (StringUtils.isBlank(phone)) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        UserEntity user = iUserService.getOne(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getPhone, phone.trim())
                .last("LIMIT 1"));
        if (user == null) {
            throw new BizException("用户不存在");
        }
        return user;
    }

    private void validateGrantable(CouponTemplate template, Long userId) {
        if (!Objects.equals(template.getStatus(), TEMPLATE_ENABLED)) {
            throw new BizException("优惠券模板已停用");
        }
        if (isVipOnly(template.getVipOnly())) {
            UserEntity user = iUserService.getById(userId);
            if (!VipSupport.isActiveUserVip(user)) {
                throw new BizException("该优惠券仅用户会员可领取");
            }
        }
        if (safeInt(template.getReceivedCount()) >= safeInt(template.getTotalStock())) {
            throw new BizException(ConsultingBizError.COUPON_UNAVAILABLE);
        }
        long userReceived = iCouponUserService.count(new LambdaQueryWrapper<CouponUser>()
                .eq(CouponUser::getUserId, userId)
                .eq(CouponUser::getTemplateId, template.getId()));
        if (userReceived >= safeInt(template.getPerUserLimit())) {
            throw new BizException("该用户已达领取上限");
        }
    }

    private void validateTemplateFields(BigDecimal amount, BigDecimal threshold, Integer consultType,
                                        java.time.LocalDateTime startTime, java.time.LocalDateTime endTime,
                                        Integer totalStock, Integer perUserLimit) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("面额必须大于0");
        }
        BigDecimal actualThreshold = defaultThreshold(threshold);
        if (actualThreshold.compareTo(BigDecimal.ZERO) < 0) {
            throw new BizException("使用门槛不能为负数");
        }
        if (consultType != null && !ConsultingEnumValidator.isValidConsultType(consultType)
                && consultType != 0) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        if (startTime == null || endTime == null || !endTime.isAfter(startTime)) {
            throw new BizException("生效结束时间必须晚于开始时间");
        }
        if (totalStock == null || totalStock <= 0) {
            throw new BizException("总库存必须大于0");
        }
        if (perUserLimit != null && perUserLimit <= 0) {
            throw new BizException("每人限领数量必须大于0");
        }
    }

    private CouponUser buildCouponUserFromTemplate(CouponTemplate template, Long userId) {
        CouponUser couponUser = new CouponUser();
        couponUser.setUserId(userId);
        couponUser.setTemplateId(template.getId());
        couponUser.setName(template.getName());
        couponUser.setStatus(CouponStatus.UNUSED.getCode());
        couponUser.setAmount(template.getAmount());
        couponUser.setThreshold(template.getThreshold());
        couponUser.setDescription(template.getDescription());
        couponUser.setUseRule(template.getUseRule());
        couponUser.setConsultType(safeInt(template.getConsultType()));
        couponUser.setVipOnly(defaultVipOnly(template.getVipOnly()));
        couponUser.setStartTime(template.getStartTime());
        couponUser.setExpireTime(template.getEndTime());
        return couponUser;
    }

    private CouponTemplateVo toVo(CouponTemplate entity) {
        CouponTemplateVo vo = new CouponTemplateVo();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    private BigDecimal defaultThreshold(BigDecimal threshold) {
        return threshold == null ? BigDecimal.ZERO : threshold;
    }

    private int defaultConsultType(Integer consultType) {
        return consultType == null ? 0 : consultType;
    }

    private int defaultVipOnly(Integer vipOnly) {
        return Objects.equals(vipOnly, 1) ? 1 : 0;
    }

    private boolean isVipOnly(Integer vipOnly) {
        return Objects.equals(vipOnly, 1);
    }

    private int defaultPerUserLimit(Integer perUserLimit) {
        return perUserLimit == null ? DEFAULT_PER_USER_LIMIT : perUserLimit;
    }

    private int defaultStatus(Integer status) {
        return status == null ? TEMPLATE_ENABLED : status;
    }

    private int safeInt(Integer value) {
        return value == null ? 0 : value;
    }
}
