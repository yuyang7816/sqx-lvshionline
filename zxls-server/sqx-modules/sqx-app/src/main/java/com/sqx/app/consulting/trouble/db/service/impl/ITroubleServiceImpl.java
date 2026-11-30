package com.sqx.app.consulting.trouble.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consulting.trouble.db.mapper.TroubleMapper;
import com.sqx.app.consulting.trouble.db.service.ITroubleService;
import com.sqx.app.consulting.trouble.domain.entity.Trouble;
import org.springframework.stereotype.Service;

/**
 * 法律分类 服务实现类
 */
@Service
public class ITroubleServiceImpl extends ServiceImpl<TroubleMapper, Trouble> implements ITroubleService {
}
