package com.sqx.app.base.user.service;

import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.user.domain.vo.UserVo;

/**
 * 用户资料组装（含律师扩展字段）
 */
public interface UserProfileService {

    /**
     * 组装用户资料 VO
     */
    UserVo buildUserVo(UserEntity userEntity);
}
