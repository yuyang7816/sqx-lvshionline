package com.sqx.app.consulting.consultingProfile.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consulting.consultingProfile.db.mapper.ConsultingProfileMapper;
import com.sqx.app.consulting.consultingProfile.db.service.IConsultingProfileService;
import com.sqx.app.consulting.consultingProfile.domain.entity.ConsultingProfile;
import org.springframework.stereotype.Service;

/**
 * 当事人档案 服务实现类
 */
@Service
public class IConsultingProfileServiceImpl extends ServiceImpl<ConsultingProfileMapper, ConsultingProfile> implements IConsultingProfileService {
}
