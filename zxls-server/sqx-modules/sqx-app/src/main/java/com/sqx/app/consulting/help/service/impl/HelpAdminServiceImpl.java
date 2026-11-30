package com.sqx.app.consulting.help.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.consulting.help.db.service.IHelpArticleService;
import com.sqx.app.consulting.help.db.service.IHelpCategoryService;
import com.sqx.app.consulting.help.domain.bo.HelpArticleInfoBo;
import com.sqx.app.consulting.help.domain.bo.HelpArticlePageBo;
import com.sqx.app.consulting.help.domain.bo.HelpArticleSaveBo;
import com.sqx.app.consulting.help.domain.bo.HelpArticleUpdateBo;
import com.sqx.app.consulting.help.domain.bo.HelpCategoryInfoBo;
import com.sqx.app.consulting.help.domain.bo.HelpCategoryPageBo;
import com.sqx.app.consulting.help.domain.bo.HelpCategorySaveBo;
import com.sqx.app.consulting.help.domain.bo.HelpCategoryUpdateBo;
import com.sqx.app.consulting.help.domain.entity.HelpArticle;
import com.sqx.app.consulting.help.domain.entity.HelpCategory;
import com.sqx.app.consulting.help.domain.vo.HelpArticleVo;
import com.sqx.app.consulting.help.domain.vo.HelpCategoryVo;
import com.sqx.app.consulting.help.service.HelpAdminService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 管理端帮助中心服务实现（§6）
 */
@Service
public class HelpAdminServiceImpl implements HelpAdminService {

    private static final int STATUS_ENABLED = 1;

    @Resource
    private IHelpCategoryService iHelpCategoryService;
    @Resource
    private IHelpArticleService iHelpArticleService;

    @Override
    public IPage<HelpCategoryVo> categoryPage(HelpCategoryPageBo bo) {
        Page<HelpCategory> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<HelpCategory> wrapper = buildCategoryWrapper(bo.getName(), bo.getStatus());
        IPage<HelpCategory> entityPage = iHelpCategoryService.page(page, wrapper);
        return PageUtil.copyPage(entityPage, toCategoryVoList(entityPage.getRecords()));
    }

    @Override
    public List<HelpCategoryVo> categoryListAll() {
        LambdaQueryWrapper<HelpCategory> wrapper = new LambdaQueryWrapper<HelpCategory>()
                .orderByAsc(HelpCategory::getSort)
                .orderByDesc(HelpCategory::getId);
        return toCategoryVoList(iHelpCategoryService.list(wrapper));
    }

    @Override
    public HelpCategoryVo categoryInfo(HelpCategoryInfoBo bo) {
        return toCategoryVo(requireCategory(bo.getId()));
    }

    @Override
    public void categorySave(HelpCategorySaveBo bo) {
        HelpCategory category = new HelpCategory();
        category.setName(bo.getName().trim());
        category.setSort(defaultSort(bo.getSort()));
        category.setStatus(defaultStatus(bo.getStatus()));
        iHelpCategoryService.save(category);
    }

    @Override
    public void categoryUpdate(HelpCategoryUpdateBo bo) {
        requireCategory(bo.getId());
        HelpCategory category = new HelpCategory();
        category.setId(bo.getId());
        category.setName(bo.getName().trim());
        category.setSort(defaultSort(bo.getSort()));
        category.setStatus(defaultStatus(bo.getStatus()));
        iHelpCategoryService.updateById(category);
    }

    @Override
    public void categoryDelete(HelpCategoryInfoBo bo) {
        requireCategory(bo.getId());
        long articleCount = iHelpArticleService.count(new LambdaQueryWrapper<HelpArticle>()
                .eq(HelpArticle::getCategoryId, bo.getId()));
        if (articleCount > 0) {
            throw new BizException("该分类下仍有帮助文章，不可删除");
        }
        iHelpCategoryService.removeById(bo.getId());
    }

    @Override
    public IPage<HelpArticleVo> articlePage(HelpArticlePageBo bo) {
        Page<HelpArticle> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<HelpArticle> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(bo.getTitle())) {
            wrapper.like(HelpArticle::getTitle, bo.getTitle().trim());
        }
        if (bo.getCategoryId() != null) {
            wrapper.eq(HelpArticle::getCategoryId, bo.getCategoryId());
        }
        if (bo.getStatus() != null) {
            wrapper.eq(HelpArticle::getStatus, bo.getStatus());
        }
        if (StringUtils.isNotBlank(bo.getCategoryName())) {
            List<Long> categoryIds = iHelpCategoryService.list(new LambdaQueryWrapper<HelpCategory>()
                            .like(HelpCategory::getName, bo.getCategoryName().trim()))
                    .stream().map(HelpCategory::getId).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(categoryIds)) {
                Page<HelpArticleVo> empty = new Page<>(page.getCurrent(), page.getSize(), 0);
                empty.setRecords(Collections.emptyList());
                return empty;
            }
            wrapper.in(HelpArticle::getCategoryId, categoryIds);
        }
        wrapper.orderByAsc(HelpArticle::getSort).orderByDesc(HelpArticle::getId);

        IPage<HelpArticle> entityPage = iHelpArticleService.page(page, wrapper);
        Map<Long, String> categoryNameMap = loadCategoryNameMap(entityPage.getRecords());
        List<HelpArticleVo> voList = entityPage.getRecords().stream()
                .map(article -> toArticleVo(article, categoryNameMap.get(article.getCategoryId())))
                .collect(Collectors.toList());
        return PageUtil.copyPage(entityPage, voList);
    }

    @Override
    public HelpArticleVo articleInfo(HelpArticleInfoBo bo) {
        HelpArticle article = requireArticle(bo.getId());
        HelpCategory category = iHelpCategoryService.getById(article.getCategoryId());
        return toArticleVo(article, category == null ? null : category.getName());
    }

    @Override
    public void articleSave(HelpArticleSaveBo bo) {
        requireCategory(bo.getCategoryId());
        HelpArticle article = new HelpArticle();
        article.setCategoryId(bo.getCategoryId());
        article.setTitle(bo.getTitle().trim());
        article.setContent(StringUtils.defaultString(bo.getContent()));
        article.setSort(defaultSort(bo.getSort()));
        article.setStatus(defaultStatus(bo.getStatus()));
        iHelpArticleService.save(article);
    }

    @Override
    public void articleUpdate(HelpArticleUpdateBo bo) {
        requireArticle(bo.getId());
        requireCategory(bo.getCategoryId());
        HelpArticle article = new HelpArticle();
        article.setId(bo.getId());
        article.setCategoryId(bo.getCategoryId());
        article.setTitle(bo.getTitle().trim());
        article.setContent(StringUtils.defaultString(bo.getContent()));
        article.setSort(defaultSort(bo.getSort()));
        article.setStatus(defaultStatus(bo.getStatus()));
        iHelpArticleService.updateById(article);
    }

    @Override
    public void articleDelete(HelpArticleInfoBo bo) {
        requireArticle(bo.getId());
        iHelpArticleService.removeById(bo.getId());
    }

    private LambdaQueryWrapper<HelpCategory> buildCategoryWrapper(String name, Integer status) {
        LambdaQueryWrapper<HelpCategory> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(name)) {
            wrapper.like(HelpCategory::getName, name.trim());
        }
        if (status != null) {
            wrapper.eq(HelpCategory::getStatus, status);
        }
        wrapper.orderByAsc(HelpCategory::getSort).orderByDesc(HelpCategory::getId);
        return wrapper;
    }

    private HelpCategory requireCategory(Long id) {
        HelpCategory category = iHelpCategoryService.getById(id);
        if (Objects.isNull(category)) {
            throw new BizException("帮助分类不存在");
        }
        return category;
    }

    private HelpArticle requireArticle(Long id) {
        HelpArticle article = iHelpArticleService.getById(id);
        if (Objects.isNull(article)) {
            throw new BizException("帮助文章不存在");
        }
        return article;
    }

    private int defaultSort(Integer sort) {
        return sort == null ? 0 : sort;
    }

    private int defaultStatus(Integer status) {
        return status == null ? STATUS_ENABLED : status;
    }

    private List<HelpCategoryVo> toCategoryVoList(List<HelpCategory> categories) {
        if (CollectionUtils.isEmpty(categories)) {
            return Collections.emptyList();
        }
        List<HelpCategoryVo> voList = new ArrayList<>(categories.size());
        for (HelpCategory category : categories) {
            voList.add(toCategoryVo(category));
        }
        return voList;
    }

    private HelpCategoryVo toCategoryVo(HelpCategory category) {
        HelpCategoryVo vo = new HelpCategoryVo();
        BeanUtils.copyProperties(category, vo);
        return vo;
    }

    private Map<Long, String> loadCategoryNameMap(List<HelpArticle> articles) {
        if (CollectionUtils.isEmpty(articles)) {
            return Collections.emptyMap();
        }
        List<Long> categoryIds = articles.stream().map(HelpArticle::getCategoryId).distinct().collect(Collectors.toList());
        return iHelpCategoryService.listByIds(categoryIds).stream()
                .collect(Collectors.toMap(HelpCategory::getId, HelpCategory::getName, (a, b) -> a));
    }

    private HelpArticleVo toArticleVo(HelpArticle article, String categoryName) {
        HelpArticleVo vo = new HelpArticleVo();
        BeanUtils.copyProperties(article, vo);
        vo.setCategoryName(categoryName);
        return vo;
    }
}
