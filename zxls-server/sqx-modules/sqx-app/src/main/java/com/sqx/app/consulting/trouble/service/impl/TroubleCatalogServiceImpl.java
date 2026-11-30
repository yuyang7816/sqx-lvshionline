package com.sqx.app.consulting.trouble.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.app.consulting.trouble.db.service.ITroubleService;
import com.sqx.app.consulting.trouble.domain.entity.Trouble;
import com.sqx.app.consulting.trouble.domain.vo.TroubleGroupVo;
import com.sqx.app.consulting.trouble.domain.vo.TroubleListVo;
import com.sqx.app.consulting.trouble.service.TroubleCatalogService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 法律分类目录服务实现
 */
@Service
public class TroubleCatalogServiceImpl implements TroubleCatalogService {

    @Resource
    private ITroubleService iTroubleService;

    @Override
    public List<TroubleListVo> listAll() {
        List<Trouble> troubles = iTroubleService.list(new QueryWrapper<Trouble>().lambda()
                .eq(Trouble::getParentId, 0L)
                .orderByAsc(Trouble::getSort)
                .orderByAsc(Trouble::getId));
        if (CollectionUtils.isEmpty(troubles)) {
            // 兼容未跑迁移的旧库：无 parent_id 过滤时退化为全量
            troubles = iTroubleService.list(new QueryWrapper<Trouble>().lambda()
                    .orderByAsc(Trouble::getSort)
                    .orderByAsc(Trouble::getId));
        }
        return toListVos(troubles);
    }

    @Override
    public List<TroubleGroupVo> listGrouped() {
        List<Trouble> all = iTroubleService.list(new QueryWrapper<Trouble>().lambda()
                .orderByAsc(Trouble::getSort)
                .orderByAsc(Trouble::getId));
        if (CollectionUtils.isEmpty(all)) {
            return new ArrayList<>();
        }
        Map<Long, TroubleGroupVo> groups = new LinkedHashMap<>();
        for (Trouble t : all) {
            long parentId = t.getParentId() == null ? 0L : t.getParentId();
            if (parentId == 0L) {
                TroubleGroupVo g = new TroubleGroupVo();
                g.setId(t.getId());
                g.setTroubleId(t.getId());
                g.setName(t.getName());
                g.setTroubleTypeName(t.getName());
                g.setImageUrl(t.getIcon());
                g.setTroubles(new ArrayList<>());
                groups.put(t.getId(), g);
            }
        }
        for (Trouble t : all) {
            long parentId = t.getParentId() == null ? 0L : t.getParentId();
            if (parentId == 0L) {
                continue;
            }
            TroubleGroupVo g = groups.get(parentId);
            if (g == null) {
                continue;
            }
            g.getTroubles().add(toListVo(t));
        }
        // 若无二级数据，退化为「全部法律问题」单组扁平
        if (groups.isEmpty()) {
            TroubleGroupVo flat = new TroubleGroupVo();
            flat.setId(0L);
            flat.setTroubleId(0L);
            flat.setName("全部法律问题");
            flat.setTroubleTypeName("全部法律问题");
            flat.setTroubles(toListVos(all));
            return Collections.singletonList(flat);
        }
        return new ArrayList<>(groups.values());
    }

    @Override
    public Set<Long> expandTroubleIds(Collection<Long> troubleIds) {
        if (CollectionUtils.isEmpty(troubleIds)) {
            return Collections.emptySet();
        }
        Set<Long> input = troubleIds.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        if (input.isEmpty()) {
            return Collections.emptySet();
        }
        Set<Long> result = new HashSet<>(input);
        // 选中一级：展开全部二级
        List<Trouble> children = iTroubleService.list(new QueryWrapper<Trouble>().lambda()
                .in(Trouble::getParentId, input));
        if (CollectionUtils.isNotEmpty(children)) {
            for (Trouble c : children) {
                result.add(c.getId());
            }
        }
        // 选中二级：同时匹配挂在一级上的律师
        List<Trouble> selected = iTroubleService.listByIds(input);
        if (CollectionUtils.isNotEmpty(selected)) {
            for (Trouble t : selected) {
                if (t.getParentId() != null && t.getParentId() > 0) {
                    result.add(t.getParentId());
                }
            }
        }
        return result;
    }

    private List<TroubleListVo> toListVos(List<Trouble> troubles) {
        List<TroubleListVo> result = new ArrayList<>(troubles.size());
        for (Trouble trouble : troubles) {
            result.add(toListVo(trouble));
        }
        return result;
    }

    private TroubleListVo toListVo(Trouble trouble) {
        TroubleListVo vo = new TroubleListVo();
        vo.setId(trouble.getId());
        vo.setTroubleId(trouble.getId());
        vo.setParentId(trouble.getParentId() == null ? 0L : trouble.getParentId());
        vo.setName(trouble.getName());
        vo.setImageUrl(trouble.getIcon());
        vo.setBannerImage(trouble.getBannerImage());
        vo.setSort(trouble.getSort());
        vo.setDescription(trouble.getDescription());
        return vo;
    }
}
