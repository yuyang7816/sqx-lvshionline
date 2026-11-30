package com.sqx.app.consulting.trouble.service;

import com.sqx.app.consulting.trouble.domain.vo.TroubleGroupVo;
import com.sqx.app.consulting.trouble.domain.vo.TroubleListVo;

import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * 法律分类目录服务
 */
public interface TroubleCatalogService {

    /**
     * 一级法律分类列表（首页金刚区 / 入驻擅长）
     */
    List<TroubleListVo> listAll();

    /**
     * 分组列表（筛选面板：一级 + 二级）
     */
    List<TroubleGroupVo> listGrouped();

    /**
     * 将筛选入参中的一级 ID 展开为「一级 + 其全部二级」，便于 practitioner_trouble 命中
     */
    Set<Long> expandTroubleIds(Collection<Long> troubleIds);
}
