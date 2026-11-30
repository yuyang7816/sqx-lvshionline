package com.sqx.app.base.map.strategy;

import com.sqx.app.base.map.domain.vo.AddressVo;
import com.sqx.common.core.exception.BizException;

/**
 * @author chengming
 * @since 2025/8/11
 */
public interface IMapPlatformStrategy {

    /**
     * 反向地理编码（根据经纬度获取地址信息）
     * @param lat 维度
     * @param lng 经度
     */
    AddressVo reverseGeocode(String lat, String lng);

    /**
     * 根据客户端 IP 估算城市（GPS 不可用时的兜底）
     * @param ip 客户端 IP，可为空（由地图服务商按请求侧解析）
     */
    default AddressVo locateByIp(String ip) {
        throw new BizException("当前地图平台不支持 IP 定位");
    }
}
