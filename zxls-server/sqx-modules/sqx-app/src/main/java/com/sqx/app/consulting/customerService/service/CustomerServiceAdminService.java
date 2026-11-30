package com.sqx.app.consulting.customerService.service;

import com.sqx.app.consulting.customerService.domain.bo.CustomerServiceConfigUpdateBo;
import com.sqx.app.consulting.customerService.domain.vo.CustomerServiceConfigAdminVo;

/**
 * 管理端客服配置服务（§6）
 */
public interface CustomerServiceAdminService {

    CustomerServiceConfigAdminVo getConfig();

    void updateConfig(CustomerServiceConfigUpdateBo bo);
}
