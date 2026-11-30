package com.sqx.app.consulting.help.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.help.domain.bo.HelpArticleInfoBo;
import com.sqx.app.consulting.help.domain.bo.HelpArticlePageBo;
import com.sqx.app.consulting.help.domain.bo.HelpArticleSaveBo;
import com.sqx.app.consulting.help.domain.bo.HelpArticleUpdateBo;
import com.sqx.app.consulting.help.domain.bo.HelpCategoryInfoBo;
import com.sqx.app.consulting.help.domain.bo.HelpCategoryPageBo;
import com.sqx.app.consulting.help.domain.bo.HelpCategorySaveBo;
import com.sqx.app.consulting.help.domain.bo.HelpCategoryUpdateBo;
import com.sqx.app.consulting.help.domain.vo.HelpArticleVo;
import com.sqx.app.consulting.help.domain.vo.HelpCategoryVo;

import java.util.List;

/**
 * 管理端帮助中心服务（§6）
 */
public interface HelpAdminService {

    IPage<HelpCategoryVo> categoryPage(HelpCategoryPageBo bo);

    List<HelpCategoryVo> categoryListAll();

    HelpCategoryVo categoryInfo(HelpCategoryInfoBo bo);

    void categorySave(HelpCategorySaveBo bo);

    void categoryUpdate(HelpCategoryUpdateBo bo);

    void categoryDelete(HelpCategoryInfoBo bo);

    IPage<HelpArticleVo> articlePage(HelpArticlePageBo bo);

    HelpArticleVo articleInfo(HelpArticleInfoBo bo);

    void articleSave(HelpArticleSaveBo bo);

    void articleUpdate(HelpArticleUpdateBo bo);

    void articleDelete(HelpArticleInfoBo bo);
}
