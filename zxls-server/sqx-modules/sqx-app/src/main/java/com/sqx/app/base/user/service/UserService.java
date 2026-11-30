package com.sqx.app.base.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.domain.bo.DeleteUserBO;
import com.sqx.app.base.user.domain.bo.ForgetPasswordBO;
import com.sqx.app.base.user.domain.bo.ListUserBO;
import com.sqx.app.base.user.domain.bo.UpdateUserBO;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.user.domain.vo.AdminUserOverviewVo;
import com.sqx.app.base.user.domain.vo.UserVo;
import com.sqx.common.core.domain.Result;

import java.util.List;

/**
 * @author chengming
 * @since 2025/4/24
 */
public interface UserService {
    Result<UserVo> info(Long userId);

    Result<Void> forgetPassword(ForgetPasswordBO forgetPasswordBO);

    Page<UserEntity> list(ListUserBO listUserBO);

    void update(Long userId, UpdateUserBO updateUserBO);

    void updateAvatar(Long userId, String avatar);

    void logOff(Long userId, String reason);

    void delete(DeleteUserBO deleteUserBO);

    AdminUserOverviewVo overview(Long userId);
}
