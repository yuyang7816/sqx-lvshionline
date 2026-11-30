package com.sqx.app.base.region.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.region.db.service.IRegionCityService;
import com.sqx.app.base.region.domain.bo.RegionCityInfoBo;
import com.sqx.app.base.region.domain.bo.RegionCityPageBo;
import com.sqx.app.base.region.domain.bo.RegionCitySaveBo;
import com.sqx.app.base.region.domain.bo.RegionCityUpdateBo;
import com.sqx.app.base.region.domain.entity.RegionCity;
import com.sqx.app.base.region.domain.vo.RegionCityAdminVo;
import com.sqx.app.base.region.service.RegionAdminService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class RegionAdminServiceImpl implements RegionAdminService {

    @Resource
    private IRegionCityService iRegionCityService;

    @Override
    public IPage<RegionCityAdminVo> page(RegionCityPageBo bo) {
        Page<RegionCity> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<RegionCity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(bo.getCityName())) {
            wrapper.like(RegionCity::getCityName, bo.getCityName().trim());
        }
        if (bo.getStatus() != null) {
            wrapper.eq(RegionCity::getStatus, bo.getStatus());
        }
        wrapper.orderByDesc(RegionCity::getHot).orderByAsc(RegionCity::getSortOrder).orderByDesc(RegionCity::getId);
        IPage<RegionCity> entityPage = iRegionCityService.page(page, wrapper);
        List<RegionCityAdminVo> list = new ArrayList<>();
        for (RegionCity city : entityPage.getRecords()) {
            list.add(toVo(city));
        }
        return PageUtil.copyPage(entityPage, list);
    }

    @Override
    public RegionCityAdminVo info(RegionCityInfoBo bo) {
        return toVo(requireCity(bo.getId()));
    }

    @Override
    public void save(RegionCitySaveBo bo) {
        assertUniqueCode(bo.getCityCode(), null);
        RegionCity city = new RegionCity();
        city.setCityCode(bo.getCityCode().trim());
        city.setCityName(bo.getCityName().trim());
        city.setHot(bo.getHot() == null ? 0 : bo.getHot());
        city.setSortOrder(bo.getSortOrder() == null ? 0 : bo.getSortOrder());
        city.setStatus(bo.getStatus());
        iRegionCityService.save(city);
    }

    @Override
    public void update(RegionCityUpdateBo bo) {
        requireCity(bo.getId());
        assertUniqueCode(bo.getCityCode(), bo.getId());
        RegionCity city = new RegionCity();
        city.setId(bo.getId());
        city.setCityCode(bo.getCityCode().trim());
        city.setCityName(bo.getCityName().trim());
        city.setHot(bo.getHot() == null ? 0 : bo.getHot());
        city.setSortOrder(bo.getSortOrder() == null ? 0 : bo.getSortOrder());
        city.setStatus(bo.getStatus());
        iRegionCityService.updateById(city);
    }

    @Override
    public void delete(RegionCityInfoBo bo) {
        requireCity(bo.getId());
        iRegionCityService.removeById(bo.getId());
    }

    private RegionCity requireCity(Long id) {
        RegionCity city = iRegionCityService.getById(id);
        if (city == null) {
            throw new BizException("城市不存在");
        }
        return city;
    }

    private void assertUniqueCode(String cityCode, Long excludeId) {
        LambdaQueryWrapper<RegionCity> wrapper = new LambdaQueryWrapper<RegionCity>()
                .eq(RegionCity::getCityCode, cityCode.trim());
        if (excludeId != null) {
            wrapper.ne(RegionCity::getId, excludeId);
        }
        if (iRegionCityService.count(wrapper) > 0) {
            throw new BizException("城市编码已存在");
        }
    }

    private RegionCityAdminVo toVo(RegionCity city) {
        RegionCityAdminVo vo = new RegionCityAdminVo();
        vo.setId(city.getId());
        vo.setCityCode(city.getCityCode());
        vo.setCityName(city.getCityName());
        vo.setHot(city.getHot());
        vo.setSortOrder(city.getSortOrder());
        vo.setStatus(Objects.equals(city.getStatus(), 0) ? 0 : 1);
        return vo;
    }
}
