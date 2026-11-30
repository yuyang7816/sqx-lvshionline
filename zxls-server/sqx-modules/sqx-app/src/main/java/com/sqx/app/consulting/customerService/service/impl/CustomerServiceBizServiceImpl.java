package com.sqx.app.consulting.customerService.service.impl;

import com.sqx.app.base.constants.SysConfigConstant;
import com.sqx.app.consulting.customerService.domain.vo.CustomerServiceConfigVo;
import com.sqx.app.consulting.customerService.service.CustomerServiceBizService;
import com.sqx.app.consulting.customerService.support.CustomerServiceSysConfigSupport;
import com.sqx.system.db.service.ISysConfigService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 客服配置：读取 sys_config
 */
@Service
public class CustomerServiceBizServiceImpl implements CustomerServiceBizService {

    @Resource
    private ISysConfigService iSysConfigService;

    @Override
    public CustomerServiceConfigVo getConfig() {
        Map<String, String> map = CustomerServiceSysConfigSupport.load(iSysConfigService);
        CustomerServiceConfigVo vo = new CustomerServiceConfigVo();
        vo.setType(CustomerServiceSysConfigSupport.parseType(map.get(SysConfigConstant.CustomerService.TYPE)));
        vo.setPhone(CustomerServiceSysConfigSupport.blankToEmpty(map.get(SysConfigConstant.CustomerService.PHONE)));
        vo.setWxQrcodeUrl(CustomerServiceSysConfigSupport.blankToEmpty(map.get(SysConfigConstant.CustomerService.WX_QRCODE)));
        vo.setWecomQrcodeUrl(CustomerServiceSysConfigSupport.blankToEmpty(map.get(SysConfigConstant.CustomerService.WECOM_QRCODE)));
        return vo;
    }
}
