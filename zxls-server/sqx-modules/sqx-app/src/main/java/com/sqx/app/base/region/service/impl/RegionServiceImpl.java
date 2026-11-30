package com.sqx.app.base.region.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.app.base.region.db.service.IRegionCityService;
import com.sqx.app.base.region.domain.entity.RegionCity;
import com.sqx.app.base.region.domain.vo.CityVo;
import com.sqx.app.base.region.service.RegionService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 城市业务服务实现
 */
@Service
public class RegionServiceImpl implements RegionService {

    @Resource
    private IRegionCityService iRegionCityService;

    @Override
    public List<CityVo> listCities() {
        List<RegionCity> cities = iRegionCityService.list(new QueryWrapper<RegionCity>().lambda()
                .and(w -> w.eq(RegionCity::getStatus, 1).or().isNull(RegionCity::getStatus))
                .orderByDesc(RegionCity::getHot)
                .orderByAsc(RegionCity::getSortOrder));
        if (cities.isEmpty()) {
            return defaultCities();
        }
        List<CityVo> result = new ArrayList<>(cities.size());
        for (RegionCity city : cities) {
            result.add(toVo(city));
        }
        return result;
    }

    private List<CityVo> defaultCities() {
        List<CityVo> list = new ArrayList<>();
        list.add(buildCity("610100", "西安", true));
        list.add(buildCity("110100", "北京", true));
        list.add(buildCity("310100", "上海", true));
        list.add(buildCity("440100", "广州", false));
        list.add(buildCity("440300", "深圳", false));
        return list;
    }

    private CityVo toVo(RegionCity city) {
        CityVo vo = new CityVo();
        vo.setCityCode(city.getCityCode());
        vo.setCityName(city.getCityName());
        vo.setHot(Integer.valueOf(1).equals(city.getHot()));
        return vo;
    }

    private CityVo buildCity(String code, String name, boolean hot) {
        CityVo vo = new CityVo();
        vo.setCityCode(code);
        vo.setCityName(name);
        vo.setHot(hot);
        return vo;
    }
}
