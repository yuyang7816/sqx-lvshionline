package com.sqx.app.consulting.follow.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.follow.domain.bo.FollowAdminPageBo;
import com.sqx.app.consulting.follow.domain.vo.FollowAdminVo;

public interface FollowAdminService {

    IPage<FollowAdminVo> page(FollowAdminPageBo bo);
}
