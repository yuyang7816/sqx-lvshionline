package com.sqx.app.base.region.service;

import com.sqx.app.base.region.domain.vo.CityVo;

import java.util.List;

/**
 * 城市业务服务
 */
public interface RegionService {

    List<CityVo> listCities();
}
