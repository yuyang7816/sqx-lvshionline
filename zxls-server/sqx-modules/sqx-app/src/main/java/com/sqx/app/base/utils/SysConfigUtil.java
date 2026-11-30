package com.sqx.app.base.utils;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.SpringContextHolder;
import com.sqx.common.redis.utils.RedisKeys;
import com.sqx.common.redis.utils.RedisUtil;
import com.sqx.system.db.entity.SysConfigEntity;
import com.sqx.system.db.service.ISysConfigService;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

/**
 * 系统配置工具类。
 * <p>优先读 Redis；未命中时回源 DB 并回填缓存（避免 key 前缀切换 / 缓存未预热导致「系统配置不存在」）。</p>
 */
@Slf4j
public class SysConfigUtil {

    /**
     * 获取系统配置
     *
     * @param paramKey key
     * @return 配置实体
     */
    public static SysConfigEntity getConfig(String paramKey) {
        String key = RedisKeys.SYS_CONFIG_KEY + paramKey;
        if (RedisUtil.hasKey(key)) {
            try {
                String configJson = RedisUtil.getCacheObject(key);
                SysConfigEntity cached = JSONObject.parseObject(configJson, SysConfigEntity.class);
                if (Objects.nonNull(cached) && Objects.nonNull(cached.getParamValue())) {
                    return cached;
                }
            } catch (Exception e) {
                log.warn("解析系统配置缓存失败，将回源 DB。key={}", paramKey, e);
            }
        }

        SysConfigEntity fromDb = loadFromDb(paramKey);
        if (Objects.nonNull(fromDb)) {
            try {
                RedisUtil.setCacheObject(key, JSONObject.toJSONString(fromDb));
            } catch (Exception e) {
                log.warn("回填系统配置缓存失败 key={}", paramKey, e);
            }
            return fromDb;
        }

        throw new BizException(AppError.CONFIG_NOT_FOUND);
    }

    /**
     * 获取系统配置的值
     *
     * @param paramKey key
     * @return 配置值
     */
    public static String getConfigValue(String paramKey) {
        return getConfig(paramKey).getParamValue();
    }

    private static SysConfigEntity loadFromDb(String paramKey) {
        try {
            ISysConfigService configService = SpringContextHolder.getBean(ISysConfigService.class);
            if (configService == null) {
                return null;
            }
            return configService.getOne(new LambdaQueryWrapper<SysConfigEntity>()
                    .eq(SysConfigEntity::getParamKey, paramKey)
                    .last("LIMIT 1"));
        } catch (Exception e) {
            log.warn("回源加载系统配置失败 key={}", paramKey, e);
            return null;
        }
    }
}
