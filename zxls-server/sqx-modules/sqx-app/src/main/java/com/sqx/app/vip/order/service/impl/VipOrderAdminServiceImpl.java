package com.sqx.app.vip.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.vip.order.db.service.IVipOrderService;
import com.sqx.app.vip.order.domain.bo.VipOrderAdminPageBo;
import com.sqx.app.vip.order.domain.entity.VipOrder;
import com.sqx.app.vip.order.domain.vo.VipOrderAdminVo;
import com.sqx.app.vip.order.service.VipOrderAdminService;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class VipOrderAdminServiceImpl implements VipOrderAdminService {

    @Resource
    private IVipOrderService iVipOrderService;
    @Resource
    private IUserService iUserService;

    @Override
    public IPage<VipOrderAdminVo> page(VipOrderAdminPageBo bo) {
        Page<VipOrder> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<VipOrder> wrapper = new LambdaQueryWrapper<>();
        if (bo.getUserId() != null) {
            wrapper.eq(VipOrder::getUserId, bo.getUserId());
        }
        if (bo.getTargetRole() != null) {
            wrapper.eq(VipOrder::getTargetRole, bo.getTargetRole());
        }
        if (bo.getOrderStatus() != null) {
            wrapper.eq(VipOrder::getOrderStatus, bo.getOrderStatus());
        }
        if (StringUtils.isNotBlank(bo.getOrderNo())) {
            wrapper.like(VipOrder::getOrderNo, bo.getOrderNo().trim());
        }
        if (StringUtils.isNotBlank(bo.getPhone())) {
            List<UserEntity> matched = iUserService.list(new LambdaQueryWrapper<UserEntity>()
                    .like(UserEntity::getPhone, bo.getPhone().trim())
                    .last("LIMIT 500"));
            if (matched.isEmpty()) {
                return PageUtil.copyPage(page, Collections.emptyList());
            }
            wrapper.in(VipOrder::getUserId, matched.stream().map(UserEntity::getUserId).collect(Collectors.toList()));
        }
        wrapper.orderByDesc(VipOrder::getId);
        IPage<VipOrder> entityPage = iVipOrderService.page(page, wrapper);
        List<Long> userIds = entityPage.getRecords().stream()
                .map(VipOrder::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, UserEntity> userMap = userIds.isEmpty()
                ? Collections.emptyMap()
                : iUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u, (a, b) -> a));
        List<VipOrderAdminVo> vos = new ArrayList<>();
        for (VipOrder order : entityPage.getRecords()) {
            VipOrderAdminVo vo = new VipOrderAdminVo();
            vo.setId(order.getId());
            vo.setOrderNo(order.getOrderNo());
            vo.setUserId(order.getUserId());
            vo.setTargetRole(order.getTargetRole());
            vo.setPlanId(order.getPlanId());
            vo.setPlanName(order.getPlanName());
            vo.setMonth(order.getMonth());
            vo.setAmount(order.getAmount());
            vo.setPayChannel(order.getPayChannel());
            vo.setOrderStatus(order.getOrderStatus());
            vo.setPayTime(order.getPayTime());
            vo.setCreateTime(order.getCreateTime());
            UserEntity user = userMap.get(order.getUserId());
            if (user != null) {
                vo.setPhone(user.getPhone());
                vo.setUserName(user.getUserName());
                vo.setIsVip(user.getIsVip());
                vo.setVipExpireTime(user.getVipExpireTime());
                vo.setPractitionerIsVip(user.getPractitionerIsVip());
                vo.setPractitionerVipExpireTime(user.getPractitionerVipExpireTime());
            }
            vos.add(vo);
        }
        return PageUtil.copyPage(entityPage, vos);
    }
}
