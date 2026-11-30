package com.sqx.app.consulting.professionalTitle.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consulting.professionalTitle.db.mapper.ProfessionalTitleMapper;
import com.sqx.app.consulting.professionalTitle.db.service.IProfessionalTitleService;
import com.sqx.app.consulting.professionalTitle.domain.entity.ProfessionalTitle;
import org.springframework.stereotype.Service;

/**
 * 职称 服务实现类
 */
@Service
public class IProfessionalTitleServiceImpl
        extends ServiceImpl<ProfessionalTitleMapper, ProfessionalTitle>
        implements IProfessionalTitleService {
}
