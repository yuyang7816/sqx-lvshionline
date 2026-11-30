package com.sqx.app.vip.order.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.vip.order.domain.bo.VipOrderAdminPageBo;
import com.sqx.app.vip.order.domain.vo.VipOrderAdminVo;

public interface VipOrderAdminService {

    IPage<VipOrderAdminVo> page(VipOrderAdminPageBo bo);
}
