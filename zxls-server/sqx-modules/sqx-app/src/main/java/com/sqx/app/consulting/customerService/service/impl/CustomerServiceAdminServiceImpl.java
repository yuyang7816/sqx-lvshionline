package com.sqx.app.consulting.customerService.service.impl;

import com.sqx.app.base.constants.SysConfigConstant;
import com.sqx.app.consulting.customerService.domain.bo.CustomerServiceConfigUpdateBo;
import com.sqx.app.consulting.customerService.domain.vo.CustomerServiceConfigAdminVo;
import com.sqx.app.consulting.customerService.service.CustomerServiceAdminService;
import com.sqx.app.consulting.customerService.support.CustomerServiceSysConfigSupport;
import com.sqx.system.db.service.ISysConfigService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 管理端客服配置：读写 sys_config
 */
@Service
public class CustomerServiceAdminServiceImpl implements CustomerServiceAdminService {

    @Resource
    private ISysConfigService iSysConfigService;

    @Override
    public CustomerServiceConfigAdminVo getConfig() {
        Map<String, String> map = CustomerServiceSysConfigSupport.load(iSysConfigService);
        CustomerServiceConfigAdminVo vo = new CustomerServiceConfigAdminVo();
        vo.setType(CustomerServiceSysConfigSupport.parseType(map.get(SysConfigConstant.CustomerService.TYPE)));
        vo.setPhone(CustomerServiceSysConfigSupport.blankToEmpty(map.get(SysConfigConstant.CustomerService.PHONE)));
        vo.setWxQrcodeUrl(CustomerServiceSysConfigSupport.blankToEmpty(map.get(SysConfigConstant.CustomerService.WX_QRCODE)));
        vo.setWecomQrcodeUrl(CustomerServiceSysConfigSupport.blankToEmpty(map.get(SysConfigConstant.CustomerService.WECOM_QRCODE)));
        return vo;
    }

    @Override
    public void updateConfig(CustomerServiceConfigUpdateBo bo) {
        int type = CustomerServiceSysConfigSupport.parseType(
                bo.getType() == null ? null : String.valueOf(bo.getType()));
        CustomerServiceSysConfigSupport.upsert(iSysConfigService,
                SysConfigConstant.CustomerService.TYPE, String.valueOf(type),
                "客服展示类型：1电话 2客服微信码 3企业微信码");
        CustomerServiceSysConfigSupport.upsert(iSysConfigService,
                SysConfigConstant.CustomerService.PHONE, bo.getPhone(),
                "客服电话（type=1）");
        CustomerServiceSysConfigSupport.upsert(iSysConfigService,
                SysConfigConstant.CustomerService.WX_QRCODE, bo.getWxQrcodeUrl(),
                "客服微信码图片地址（type=2）");
        CustomerServiceSysConfigSupport.upsert(iSysConfigService,
                SysConfigConstant.CustomerService.WECOM_QRCODE, bo.getWecomQrcodeUrl(),
                "企业微信码图片地址（type=3）");
    }
}
