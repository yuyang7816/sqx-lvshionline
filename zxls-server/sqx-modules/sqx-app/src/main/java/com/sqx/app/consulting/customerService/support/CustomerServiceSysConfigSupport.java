package com.sqx.app.consulting.customerService.support;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.constants.SysConfigConstant;
import com.sqx.common.redis.utils.RedisKeys;
import com.sqx.common.redis.utils.RedisUtil;
import com.sqx.system.db.entity.SysConfigEntity;
import com.sqx.system.db.service.ISysConfigService;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 客服配置读写 sys_config
 */
public final class CustomerServiceSysConfigSupport {

    public static final int TYPE_PHONE = 1;
    public static final int TYPE_WX_QRCODE = 2;
    public static final int TYPE_WECOM_QRCODE = 3;

    private static final String PARAM_TYPE = "biz";
    private static final String PARAM_TYPE_DESC = "咨询业务";

    private CustomerServiceSysConfigSupport() {
    }

    public static Map<String, String> load(ISysConfigService sysConfigService) {
        List<String> keys = Arrays.asList(
                SysConfigConstant.CustomerService.TYPE,
                SysConfigConstant.CustomerService.PHONE,
                SysConfigConstant.CustomerService.WX_QRCODE,
                SysConfigConstant.CustomerService.WECOM_QRCODE);
        List<SysConfigEntity> list = sysConfigService.list(new LambdaQueryWrapper<SysConfigEntity>()
                .in(SysConfigEntity::getParamKey, keys));
        Map<String, String> map = new HashMap<>();
        if (list != null) {
            for (SysConfigEntity item : list) {
                if (item != null && StringUtils.isNotBlank(item.getParamKey())) {
                    map.put(item.getParamKey(), item.getParamValue());
                }
            }
        }
        return map;
    }

    public static int parseType(String raw) {
        if (StringUtils.isBlank(raw)) {
            return TYPE_PHONE;
        }
        try {
            int type = Integer.parseInt(raw.trim());
            if (type == TYPE_PHONE || type == TYPE_WX_QRCODE || type == TYPE_WECOM_QRCODE) {
                return type;
            }
        } catch (NumberFormatException ignored) {
            // fallback
        }
        return TYPE_PHONE;
    }

    public static String blankToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    public static void upsert(ISysConfigService sysConfigService, String paramKey, String value, String remark) {
        SysConfigEntity entity = sysConfigService.getOne(new LambdaQueryWrapper<SysConfigEntity>()
                .eq(SysConfigEntity::getParamKey, paramKey)
                .last("LIMIT 1"));
        String paramValue = blankToEmpty(value);
        if (entity == null) {
            entity = new SysConfigEntity();
            entity.setParamKey(paramKey);
            entity.setParamValue(paramValue);
            entity.setStatus("1");
            entity.setRemark(remark);
            entity.setParamType(PARAM_TYPE);
            entity.setParamTypeDesc(PARAM_TYPE_DESC);
            sysConfigService.save(entity);
        } else {
            entity.setParamValue(paramValue);
            sysConfigService.updateById(entity);
        }
        refreshCache(entity);
    }

    private static void refreshCache(SysConfigEntity entity) {
        if (entity == null || StringUtils.isBlank(entity.getParamKey())) {
            return;
        }
        try {
            String key = RedisKeys.SYS_CONFIG_KEY + entity.getParamKey();
            RedisUtil.deleteObject(key);
            RedisUtil.setCacheObject(key, JSONObject.toJSONString(entity));
        } catch (Throwable ignored) {
            // 单测或 Redis 不可用时以库为准
        }
    }
}
