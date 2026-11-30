package com.sqx.app.consulting.consultingProfile.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.consultingProfile.domain.bo.ConsultingProfileAdminInfoBo;
import com.sqx.app.consulting.consultingProfile.domain.bo.ConsultingProfileAdminPageBo;
import com.sqx.app.consulting.consultingProfile.domain.vo.ConsultingProfileAdminVo;

/**
 * 管理端当事人档案服务
 */
public interface ConsultingProfileAdminService {

    IPage<ConsultingProfileAdminVo> page(ConsultingProfileAdminPageBo bo);

    ConsultingProfileAdminVo info(ConsultingProfileAdminInfoBo bo);
}
