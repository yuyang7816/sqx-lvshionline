package com.sqx.app.consulting.help.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.consulting.help.db.service.IHelpArticleService;
import com.sqx.app.consulting.help.db.service.IHelpCategoryService;
import com.sqx.app.consulting.help.domain.entity.HelpArticle;
import com.sqx.app.consulting.help.domain.entity.HelpCategory;
import com.sqx.app.consulting.help.domain.vo.HelpArticleInfoVo;
import com.sqx.app.consulting.help.domain.vo.HelpArticleListItemVo;
import com.sqx.app.consulting.help.domain.vo.HelpCategoryListVo;
import com.sqx.app.consulting.help.service.HelpBizService;
import com.sqx.common.core.exception.BizException;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 帮助中心业务实现
 */
@Service
public class HelpBizServiceImpl implements HelpBizService {

    private static final int STATUS_ENABLED = 1;

    @Resource
    private IHelpCategoryService iHelpCategoryService;
    @Resource
    private IHelpArticleService iHelpArticleService;

    @Override
    public List<HelpCategoryListVo> categoryList() {
        List<HelpCategory> categories = iHelpCategoryService.list(new LambdaQueryWrapper<HelpCategory>()
                .eq(HelpCategory::getStatus, STATUS_ENABLED)
                .orderByAsc(HelpCategory::getSort)
                .orderByAsc(HelpCategory::getId));
        if (CollectionUtils.isEmpty(categories)) {
            return new ArrayList<>();
        }
        List<HelpCategoryListVo> result = new ArrayList<>(categories.size());
        for (HelpCategory category : categories) {
            HelpCategoryListVo vo = new HelpCategoryListVo();
            vo.setId(category.getId());
            vo.setName(category.getName());
            vo.setParentId(0);
            List<HelpArticle> articles = iHelpArticleService.list(new LambdaQueryWrapper<HelpArticle>()
                    .eq(HelpArticle::getCategoryId, category.getId())
                    .eq(HelpArticle::getStatus, STATUS_ENABLED)
                    .orderByAsc(HelpArticle::getSort)
                    .orderByAsc(HelpArticle::getId));
            if (CollectionUtils.isNotEmpty(articles)) {
                for (HelpArticle article : articles) {
                    HelpArticleListItemVo item = new HelpArticleListItemVo();
                    item.setHelpWordId(article.getId());
                    item.setTitle(article.getTitle());
                    vo.getArticleList().add(item);
                }
            }
            result.add(vo);
        }
        return result;
    }

    @Override
    public HelpArticleInfoVo articleInfo(Long helpWordId, Long id) {
        Long articleId = Objects.nonNull(helpWordId) ? helpWordId : id;
        if (Objects.isNull(articleId)) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        HelpArticle article = iHelpArticleService.getById(articleId);
        if (Objects.isNull(article) || !Objects.equals(STATUS_ENABLED, article.getStatus())) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        HelpArticleInfoVo vo = new HelpArticleInfoVo();
        vo.setHelpWordId(article.getId());
        vo.setTitle(article.getTitle());
        vo.setContent(article.getContent());
        return vo;
    }
}
