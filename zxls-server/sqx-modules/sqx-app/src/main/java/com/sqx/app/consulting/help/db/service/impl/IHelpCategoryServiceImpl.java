package com.sqx.app.consulting.help.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consulting.help.db.mapper.HelpCategoryMapper;
import com.sqx.app.consulting.help.db.service.IHelpCategoryService;
import com.sqx.app.consulting.help.domain.entity.HelpCategory;
import org.springframework.stereotype.Service;

/**
 * 帮助分类 DB 服务实现
 */
@Service
public class IHelpCategoryServiceImpl extends ServiceImpl<HelpCategoryMapper, HelpCategory> implements IHelpCategoryService {
}
