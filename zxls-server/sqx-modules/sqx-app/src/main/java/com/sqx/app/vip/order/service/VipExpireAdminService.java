package com.sqx.app.vip.order.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.vip.order.domain.bo.VipExpireAdminPageBo;
import com.sqx.app.vip.order.domain.vo.VipExpireAdminVo;

public interface VipExpireAdminService {

    IPage<VipExpireAdminVo> page(VipExpireAdminPageBo bo);
}
