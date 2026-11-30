package com.sqx.app.consulting.customerService.service;

import com.sqx.app.consulting.customerService.domain.vo.CustomerServiceConfigVo;

/**
 * 客服配置业务服务（§4.15.4）
 */
public interface CustomerServiceBizService {

    CustomerServiceConfigVo getConfig();
}
