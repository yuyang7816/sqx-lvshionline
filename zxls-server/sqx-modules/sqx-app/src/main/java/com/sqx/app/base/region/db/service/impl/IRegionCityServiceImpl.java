package com.sqx.app.base.region.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.base.region.db.mapper.RegionCityMapper;
import com.sqx.app.base.region.db.service.IRegionCityService;
import com.sqx.app.base.region.domain.entity.RegionCity;
import org.springframework.stereotype.Service;

/**
 * 城市 DB 服务实现
 */
@Service
public class IRegionCityServiceImpl extends ServiceImpl<RegionCityMapper, RegionCity> implements IRegionCityService {
}
