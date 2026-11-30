package com.sqx.app.consulting.trouble.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerTroubleService;
import com.sqx.app.consulting.practitioner.domain.entity.PractitionerTrouble;
import com.sqx.app.consulting.trouble.db.service.ITroubleService;
import com.sqx.app.consulting.trouble.domain.bo.TroubleInfoBo;
import com.sqx.app.consulting.trouble.domain.bo.TroublePageBo;
import com.sqx.app.consulting.trouble.domain.bo.TroubleSaveBo;
import com.sqx.app.consulting.trouble.domain.bo.TroubleUpdateBo;
import com.sqx.app.consulting.trouble.domain.entity.Trouble;
import com.sqx.app.consulting.trouble.domain.vo.TroubleVo;
import com.sqx.app.consulting.trouble.service.TroubleAdminService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 管理端法律分类服务实现（§6）
 */
@Service
public class TroubleAdminServiceImpl implements TroubleAdminService {

    @Resource
    private ITroubleService iTroubleService;
    @Resource
    private IPractitionerTroubleService iPractitionerTroubleService;

    @Override
    public IPage<TroubleVo> page(TroublePageBo bo) {
        Page<Trouble> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<Trouble> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(bo.getName())) {
            wrapper.like(Trouble::getName, bo.getName().trim());
        }
        wrapper.orderByAsc(Trouble::getSort).orderByDesc(Trouble::getId);

        IPage<Trouble> entityPage = iTroubleService.page(page, wrapper);
        List<TroubleVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(entityPage.getRecords())) {
            voList = entityPage.getRecords().stream().map(this::toVo).collect(Collectors.toList());
        }
        return PageUtil.copyPage(entityPage, voList);
    }

    @Override
    public TroubleVo info(TroubleInfoBo bo) {
        return toVo(requireTrouble(bo.getId()));
    }

    @Override
    public void save(TroubleSaveBo bo) {
        validateName(bo.getName());
        Trouble trouble = new Trouble();
        trouble.setName(bo.getName().trim());
        trouble.setParentId(bo.getParentId() == null ? 0L : bo.getParentId());
        trouble.setIcon(StringUtils.trimToNull(bo.getIcon()));
        trouble.setBannerImage(StringUtils.trimToNull(bo.getBannerImage()));
        trouble.setSort(defaultSort(bo.getSort()));
        trouble.setDescription(StringUtils.trimToNull(bo.getDescription()));
        iTroubleService.save(trouble);
    }

    @Override
    public void update(TroubleUpdateBo bo) {
        requireTrouble(bo.getId());
        validateName(bo.getName());
        Trouble trouble = new Trouble();
        trouble.setId(bo.getId());
        trouble.setName(bo.getName().trim());
        trouble.setParentId(bo.getParentId() == null ? 0L : bo.getParentId());
        trouble.setIcon(StringUtils.trimToNull(bo.getIcon()));
        trouble.setBannerImage(StringUtils.trimToNull(bo.getBannerImage()));
        trouble.setSort(defaultSort(bo.getSort()));
        trouble.setDescription(StringUtils.trimToNull(bo.getDescription()));
        iTroubleService.updateById(trouble);
    }

    @Override
    public void delete(TroubleInfoBo bo) {
        requireTrouble(bo.getId());
        long linkedCount = iPractitionerTroubleService.count(new LambdaQueryWrapper<PractitionerTrouble>()
                .eq(PractitionerTrouble::getTroubleId, bo.getId()));
        if (linkedCount > 0) {
            throw new BizException("已有律师关联该法律分类，不可删除");
        }
        iTroubleService.removeById(bo.getId());
    }

    private Trouble requireTrouble(Long id) {
        Trouble trouble = iTroubleService.getById(id);
        if (Objects.isNull(trouble)) {
            throw new BizException("法律分类不存在");
        }
        return trouble;
    }

    private void validateName(String name) {
        if (StringUtils.isBlank(name)) {
            throw new BizException("法律分类名称不能为空");
        }
    }

    private int defaultSort(Integer sort) {
        return sort == null ? 0 : sort;
    }

    private TroubleVo toVo(Trouble trouble) {
        TroubleVo vo = new TroubleVo();
        BeanUtils.copyProperties(trouble, vo);
        return vo;
    }
}
