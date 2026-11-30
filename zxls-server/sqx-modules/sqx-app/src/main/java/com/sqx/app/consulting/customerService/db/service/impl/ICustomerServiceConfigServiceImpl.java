package com.sqx.app.consulting.customerService.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consulting.customerService.db.mapper.CustomerServiceConfigMapper;
import com.sqx.app.consulting.customerService.db.service.ICustomerServiceConfigService;
import com.sqx.app.consulting.customerService.domain.entity.CustomerServiceConfig;
import org.springframework.stereotype.Service;

/**
 * 客服配置 DB 服务实现
 */
@Service
public class ICustomerServiceConfigServiceImpl extends ServiceImpl<CustomerServiceConfigMapper, CustomerServiceConfig>
        implements ICustomerServiceConfigService {
}
