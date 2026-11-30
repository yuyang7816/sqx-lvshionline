package com.sqx.app.consulting.practitioner.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consulting.practitioner.db.mapper.PractitionerTroubleMapper;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerTroubleService;
import com.sqx.app.consulting.practitioner.domain.entity.PractitionerTrouble;
import org.springframework.stereotype.Service;

/**
 * 律师擅长领域关联 服务实现类
 */
@Service
public class IPractitionerTroubleServiceImpl extends ServiceImpl<PractitionerTroubleMapper, PractitionerTrouble> implements IPractitionerTroubleService {
}
