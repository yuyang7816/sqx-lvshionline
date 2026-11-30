package com.sqx.app.consulting.help.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consulting.help.db.mapper.HelpArticleMapper;
import com.sqx.app.consulting.help.db.service.IHelpArticleService;
import com.sqx.app.consulting.help.domain.entity.HelpArticle;
import org.springframework.stereotype.Service;

/**
 * 帮助文章 DB 服务实现
 */
@Service
public class IHelpArticleServiceImpl extends ServiceImpl<HelpArticleMapper, HelpArticle> implements IHelpArticleService {
}
