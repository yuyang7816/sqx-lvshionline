package com.sqx.app.consulting.help.service;

import com.sqx.app.consulting.help.domain.vo.HelpArticleInfoVo;
import com.sqx.app.consulting.help.domain.vo.HelpCategoryListVo;

import java.util.List;

/**
 * 帮助中心业务服务（§4.15.7/4.15.8）
 */
public interface HelpBizService {

    List<HelpCategoryListVo> categoryList();

    HelpArticleInfoVo articleInfo(Long helpWordId, Long id);
}
