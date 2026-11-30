package com.sqx.app.base.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.user.domain.bo.UserLogoffAuditBo;
import com.sqx.app.base.user.domain.bo.UserLogoffPageBo;
import com.sqx.app.base.user.domain.vo.UserLogoffRequestVo;

public interface UserLogoffAdminService {

    IPage<UserLogoffRequestVo> page(UserLogoffPageBo bo);

    void audit(UserLogoffAuditBo bo);
}
