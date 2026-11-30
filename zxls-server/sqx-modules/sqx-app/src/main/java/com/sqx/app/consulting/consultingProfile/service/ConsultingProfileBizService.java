package com.sqx.app.consulting.consultingProfile.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.consultingProfile.domain.bo.ConsultingProfileDeleteBo;
import com.sqx.app.consulting.consultingProfile.domain.bo.ConsultingProfileInfoBo;
import com.sqx.app.consulting.consultingProfile.domain.bo.ConsultingProfilePageBo;
import com.sqx.app.consulting.consultingProfile.domain.bo.ConsultingProfileSaveBo;
import com.sqx.app.consulting.consultingProfile.domain.bo.ConsultingProfileUpdateBo;
import com.sqx.app.consulting.consultingProfile.domain.vo.ConsultingProfileSaveVo;
import com.sqx.app.consulting.consultingProfile.domain.vo.ConsultingProfileVo;

/**
 * 当事人档案业务（§4.6）
 */
public interface ConsultingProfileBizService {

    IPage<ConsultingProfileVo> page(ConsultingProfilePageBo bo, Long userId);

    ConsultingProfileSaveVo save(ConsultingProfileSaveBo bo, Long userId);

    void update(ConsultingProfileUpdateBo bo, Long userId);

    void delete(ConsultingProfileDeleteBo bo, Long userId);

    ConsultingProfileVo info(ConsultingProfileInfoBo bo, Long userId);
}
