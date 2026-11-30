package com.sqx.app.base.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.user.domain.vo.UserVo;
import com.sqx.app.base.user.service.UserProfileService;
import com.sqx.app.consulting.common.enums.AuditStatus;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 用户资料组装实现
 */
@Service
public class UserProfileServiceImpl implements UserProfileService {

    @Resource
    private IPractitionerService iPractitionerService;

    @Override
    public UserVo buildUserVo(UserEntity userEntity) {
        UserVo vo = new UserVo();
        BeanUtils.copyProperties(userEntity, vo);
        vo.setPhoneNo(userEntity.getPhone());

        QueryWrapper<Practitioner> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(Practitioner::getUserId, userEntity.getUserId()).last("LIMIT 1");
        Practitioner practitioner = iPractitionerService.getOne(queryWrapper);
        if (Objects.nonNull(practitioner)) {
            vo.setPractitionerId(practitioner.getId());
            vo.setAuditStatus(practitioner.getAuditStatus());
            vo.setRejectReason(practitioner.getRejectReason());
            vo.setProfessionalTitle(practitioner.getTitles());
            vo.setCertified(AuditStatus.APPROVED.getCode().equals(practitioner.getAuditStatus()));
        } else {
            vo.setPractitionerId(null);
            vo.setAuditStatus(AuditStatus.NOT_APPLIED.getCode());
            vo.setCertified(false);
        }
        if (StringUtils.isBlank(vo.getProfessionalTitle())) {
            vo.setProfessionalTitle(null);
        }
        return vo;
    }
}
