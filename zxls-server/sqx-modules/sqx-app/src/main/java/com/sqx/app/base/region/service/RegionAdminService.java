package com.sqx.app.base.region.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.region.domain.bo.RegionCityInfoBo;
import com.sqx.app.base.region.domain.bo.RegionCityPageBo;
import com.sqx.app.base.region.domain.bo.RegionCitySaveBo;
import com.sqx.app.base.region.domain.bo.RegionCityUpdateBo;
import com.sqx.app.base.region.domain.vo.RegionCityAdminVo;

public interface RegionAdminService {

    IPage<RegionCityAdminVo> page(RegionCityPageBo bo);

    RegionCityAdminVo info(RegionCityInfoBo bo);

    void save(RegionCitySaveBo bo);

    void update(RegionCityUpdateBo bo);

    void delete(RegionCityInfoBo bo);
}
