package com.sqx.app.consulting.prescription.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.prescription.domain.bo.PrescriptionAdminInfoBo;
import com.sqx.app.consulting.prescription.domain.bo.PrescriptionAdminPageBo;
import com.sqx.app.consulting.prescription.domain.vo.PrescriptionAdminVo;

/**
 * 管理端处方追溯服务
 */
public interface PrescriptionAdminService {

    IPage<PrescriptionAdminVo> page(PrescriptionAdminPageBo bo);

    PrescriptionAdminVo info(PrescriptionAdminInfoBo bo);
}
