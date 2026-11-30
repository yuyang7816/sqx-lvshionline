package com.sqx.app.vip.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.support.BizTimeoutConfigSupport;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.vip.order.domain.bo.VipExpireAdminPageBo;
import com.sqx.app.vip.order.domain.vo.VipExpireAdminVo;
import com.sqx.app.vip.order.service.VipExpireAdminService;
import com.sqx.common.mybatis.utils.PageUtil;
import com.sqx.system.db.service.ISysConfigService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
public class VipExpireAdminServiceImpl implements VipExpireAdminService {

    @Resource
    private IUserService iUserService;
    @Resource
    private ISysConfigService iSysConfigService;

    @Override
    public IPage<VipExpireAdminVo> page(VipExpireAdminPageBo bo) {
        int targetRole = bo.getTargetRole() != null && bo.getTargetRole() == 2 ? 2 : 1;
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime soonEnd = now.plusDays(BizTimeoutConfigSupport.vipExpireSoonDays(iSysConfigService));
        String status = StringUtils.defaultIfBlank(bo.getExpireStatus(), "soon").trim().toLowerCase();

        Page<UserEntity> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<UserEntity> wrapper = new LambdaQueryWrapper<>();
        if (bo.getUserId() != null) {
            wrapper.eq(UserEntity::getUserId, bo.getUserId());
        }
        if (StringUtils.isNotBlank(bo.getPhone())) {
            wrapper.like(UserEntity::getPhone, bo.getPhone().trim());
        }
        if (targetRole == 2) {
            wrapper.eq(UserEntity::getPractitionerIsVip, 1);
            wrapper.isNotNull(UserEntity::getPractitionerVipExpireTime);
            applyPractitionerExpireFilter(wrapper, status, now, soonEnd);
            wrapper.orderByAsc(UserEntity::getPractitionerVipExpireTime);
        } else {
            wrapper.eq(UserEntity::getIsVip, 1);
            wrapper.isNotNull(UserEntity::getVipExpireTime);
            applyUserExpireFilter(wrapper, status, now, soonEnd);
            wrapper.orderByAsc(UserEntity::getVipExpireTime);
        }

        IPage<UserEntity> entityPage = iUserService.page(page, wrapper);
        List<VipExpireAdminVo> vos = new ArrayList<>();
        for (UserEntity user : entityPage.getRecords()) {
            vos.add(toVo(user, targetRole, now, soonEnd));
        }
        return PageUtil.copyPage(entityPage, vos);
    }

    private void applyUserExpireFilter(LambdaQueryWrapper<UserEntity> wrapper, String status,
                                       LocalDateTime now, LocalDateTime soonEnd) {
        switch (status) {
            case "expired":
                wrapper.le(UserEntity::getVipExpireTime, now);
                break;
            case "active":
                wrapper.gt(UserEntity::getVipExpireTime, soonEnd);
                break;
            case "soon":
            default:
                wrapper.gt(UserEntity::getVipExpireTime, now);
                wrapper.le(UserEntity::getVipExpireTime, soonEnd);
                break;
        }
    }

    private void applyPractitionerExpireFilter(LambdaQueryWrapper<UserEntity> wrapper, String status,
                                               LocalDateTime now, LocalDateTime soonEnd) {
        switch (status) {
            case "expired":
                wrapper.le(UserEntity::getPractitionerVipExpireTime, now);
                break;
            case "active":
                wrapper.gt(UserEntity::getPractitionerVipExpireTime, soonEnd);
                break;
            case "soon":
            default:
                wrapper.gt(UserEntity::getPractitionerVipExpireTime, now);
                wrapper.le(UserEntity::getPractitionerVipExpireTime, soonEnd);
                break;
        }
    }

    private VipExpireAdminVo toVo(UserEntity user, int targetRole, LocalDateTime now, LocalDateTime soonEnd) {
        LocalDateTime expireTime = targetRole == 2
                ? user.getPractitionerVipExpireTime()
                : user.getVipExpireTime();
        Integer vipFlag = targetRole == 2 ? user.getPractitionerIsVip() : user.getIsVip();
        long daysLeft = ChronoUnit.DAYS.between(now.toLocalDate(), expireTime.toLocalDate());

        VipExpireAdminVo vo = new VipExpireAdminVo();
        vo.setUserId(user.getUserId());
        vo.setPhone(user.getPhone());
        vo.setUserName(user.getUserName());
        vo.setTargetRole(targetRole);
        vo.setVipFlag(vipFlag);
        vo.setExpireTime(expireTime);
        vo.setDaysLeft(daysLeft);
        if (expireTime.isAfter(now) && !expireTime.isAfter(soonEnd)) {
            vo.setMonitorStatus("soon");
        } else if (!expireTime.isAfter(now)) {
            vo.setMonitorStatus("expired");
        } else {
            vo.setMonitorStatus("active");
        }
        return vo;
    }
}
