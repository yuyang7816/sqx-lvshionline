package com.sqx.app.consulting.professionalTitle.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consulting.professionalTitle.db.mapper.ProfessionalTitleTypeMapper;
import com.sqx.app.consulting.professionalTitle.db.service.IProfessionalTitleTypeService;
import com.sqx.app.consulting.professionalTitle.domain.entity.ProfessionalTitleType;
import org.springframework.stereotype.Service;

/**
 * 职称类型 服务实现类
 */
@Service
public class IProfessionalTitleTypeServiceImpl
        extends ServiceImpl<ProfessionalTitleTypeMapper, ProfessionalTitleType>
        implements IProfessionalTitleTypeService {
}
