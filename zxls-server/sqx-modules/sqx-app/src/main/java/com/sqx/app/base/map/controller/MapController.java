package com.sqx.app.base.map.controller;

import com.sqx.app.base.map.domain.vo.AddressVo;
import com.sqx.app.base.map.service.MapService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * @author chengming
 * @since 2025/7/22
 */
@Tag(name = "地图")
@RestController
@RequestMapping("app/map")
public class MapController {

    @Resource
    private MapService mapService;

    @Operation(summary = "反向地理编码（根据经纬度获取地址信息）")
    @GetMapping("reverseGeocode")
    public Result<AddressVo> reverseGeocode(String lat, String lng) {
        AddressVo vo = mapService.reverseGeocode(lat, lng);
        return Result.success(vo);
    }

    @Operation(summary = "IP 定位城市（GPS 不可用时的兜底）")
    @GetMapping("ipLocate")
    public Result<AddressVo> ipLocate(HttpServletRequest request) {
        AddressVo vo = mapService.locateByIp(resolveClientIp(request));
        return Result.success(vo);
    }

    private String resolveClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (StringUtils.isNotBlank(ip) && !"unknown".equalsIgnoreCase(ip)) {
            return ip.split(",")[0].trim();
        }
        ip = request.getHeader("X-Real-IP");
        if (StringUtils.isNotBlank(ip) && !"unknown".equalsIgnoreCase(ip)) {
            return ip.trim();
        }
        ip = request.getRemoteAddr();
        return StringUtils.isBlank(ip) ? "127.0.0.1" : ip;
    }
}
