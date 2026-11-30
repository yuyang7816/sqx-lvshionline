package com.sqx.app.consulting.practitioner.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consulting.practitioner.db.mapper.PractitionerMapper;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import org.springframework.stereotype.Service;

/**
 * 律师 服务实现类
 */
@Service
public class IPractitionerServiceImpl extends ServiceImpl<PractitionerMapper, Practitioner> implements IPractitionerService {
}
