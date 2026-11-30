package com.sqx.app.consulting.practitioner.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerListBo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerListVo;

/**
 * 律师目录服务（首页/搜索/分类）
 */
public interface PractitionerCatalogService {

    /**
     * 按法律分类/关键词/排序分页查询已入驻律师
     *
     * @param bo     查询条件
     * @param userId 当前登录用户ID，可为 null
     */
    IPage<PractitionerListVo> listByTroubleType(PractitionerListBo bo, Long userId);
}
