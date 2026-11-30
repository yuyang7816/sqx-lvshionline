package com.sqx.app.base.map.service.impl;

import com.sqx.app.base.map.domain.vo.AddressVo;
import com.sqx.app.base.map.factory.MapFactory;
import com.sqx.app.base.map.service.MapService;
import com.sqx.app.base.map.strategy.IMapPlatformStrategy;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.redis.utils.ConfigUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * @author chengming
 * @since 2025/7/22
 */
@Slf4j
@Service
public class MapServiceImpl implements MapService {

    @Override
    public AddressVo reverseGeocode(String lat, String lng) {
        if (StringUtils.isBlank(lat) || StringUtils.isBlank(lng)) {
            throw new BizException("经纬度不能为空");
        }
        try {
            double latValue = Double.parseDouble(lat.trim());
            double lngValue = Double.parseDouble(lng.trim());
            if (latValue < -90 || latValue > 90 || lngValue < -180 || lngValue > 180) {
                throw new BizException("经纬度超出有效范围");
            }
        } catch (NumberFormatException ex) {
            throw new BizException("经纬度格式不正确");
        }

        return resolvePlatform().reverseGeocode(lat, lng);
    }

    @Override
    public AddressVo locateByIp(String ip) {
        String trimmed = StringUtils.trimToEmpty(ip);
        IMapPlatformStrategy platform = resolvePlatform();
        try {
            return platform.locateByIp(trimmed);
        } catch (BizException | UnsupportedOperationException ex) {
            // 当前平台（如天地图）不支持时，回退腾讯 IP 定位
            IMapPlatformStrategy tencent = MapFactory.getInstance().getPlatform("tencent");
            if (tencent != null && tencent != platform) {
                return tencent.locateByIp(trimmed);
            }
            throw ex;
        }
    }

    private IMapPlatformStrategy resolvePlatform() {
        String mapPlatform = ConfigUtil.getConfigValue("map_platform");
        MapFactory mapFactory = MapFactory.getInstance();
        return mapFactory.getPlatform(mapPlatform);
    }
}
