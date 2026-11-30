package com.sqx.app.base.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserLogoffRequestService;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.bo.UserLogoffAuditBo;
import com.sqx.app.base.user.domain.bo.UserLogoffPageBo;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.user.domain.entity.UserLogoffRequest;
import com.sqx.app.base.user.domain.vo.UserLogoffRequestVo;
import com.sqx.app.base.user.service.UserLogoffAdminService;
import com.sqx.app.base.user.service.UserService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class UserLogoffAdminServiceImpl implements UserLogoffAdminService {

    @Resource
    private IUserLogoffRequestService iUserLogoffRequestService;
    @Resource
    private IUserService iUserService;
    @Resource
    private UserService userService;

    @Override
    public IPage<UserLogoffRequestVo> page(UserLogoffPageBo bo) {
        Page<UserLogoffRequest> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<UserLogoffRequest> wrapper = new LambdaQueryWrapper<>();
        if (bo.getStatus() != null) {
            wrapper.eq(UserLogoffRequest::getStatus, bo.getStatus());
        }
        if (StringUtils.isNotBlank(bo.getPhone())) {
            wrapper.like(UserLogoffRequest::getPhone, bo.getPhone().trim());
        }
        wrapper.orderByDesc(UserLogoffRequest::getId);
        IPage<UserLogoffRequest> entityPage = iUserLogoffRequestService.page(page, wrapper);
        List<Long> userIds = entityPage.getRecords().stream()
                .map(UserLogoffRequest::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, UserEntity> userMap = userIds.isEmpty()
                ? java.util.Collections.emptyMap()
                : iUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u, (a, b) -> a));
        List<UserLogoffRequestVo> vos = new ArrayList<>();
        for (UserLogoffRequest req : entityPage.getRecords()) {
            UserLogoffRequestVo vo = new UserLogoffRequestVo();
            vo.setId(req.getId());
            vo.setUserId(req.getUserId());
            vo.setPhone(req.getPhone());
            vo.setReason(req.getReason());
            vo.setStatus(req.getStatus());
            vo.setAuditRemark(req.getAuditRemark());
            vo.setAuditTime(req.getAuditTime());
            vo.setCreateTime(req.getCreateTime());
            UserEntity user = userMap.get(req.getUserId());
            if (user != null) {
                vo.setUserName(user.getUserName());
                if (StringUtils.isBlank(vo.getPhone())) {
                    vo.setPhone(user.getPhone());
                }
            }
            vos.add(vo);
        }
        return PageUtil.copyPage(entityPage, vos);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(UserLogoffAuditBo bo) {
        UserLogoffRequest req = iUserLogoffRequestService.getById(bo.getId());
        if (req == null) {
            throw new BizException("注销申请不存在");
        }
        if (!Objects.equals(req.getStatus(), 0)) {
            throw new BizException("该申请已处理");
        }
        if (!Objects.equals(bo.getStatus(), 1) && !Objects.equals(bo.getStatus(), 2)) {
            throw new BizException("审核结果无效");
        }
        UserLogoffRequest update = new UserLogoffRequest();
        update.setId(req.getId());
        update.setStatus(bo.getStatus());
        update.setAuditRemark(bo.getAuditRemark());
        update.setAuditTime(LocalDateTime.now());
        iUserLogoffRequestService.updateById(update);
        if (Objects.equals(bo.getStatus(), 1)) {
            userService.logOff(req.getUserId(), req.getReason());
        }
    }
}
