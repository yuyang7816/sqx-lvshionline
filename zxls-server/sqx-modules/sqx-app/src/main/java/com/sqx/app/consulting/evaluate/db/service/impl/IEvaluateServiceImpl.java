package com.sqx.app.consulting.evaluate.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consulting.evaluate.db.mapper.EvaluateMapper;
import com.sqx.app.consulting.evaluate.db.service.IEvaluateService;
import com.sqx.app.consulting.evaluate.domain.entity.Evaluate;
import org.springframework.stereotype.Service;

/**
 * 咨询评价 服务实现类
 */
@Service
public class IEvaluateServiceImpl extends ServiceImpl<EvaluateMapper, Evaluate> implements IEvaluateService {
}
