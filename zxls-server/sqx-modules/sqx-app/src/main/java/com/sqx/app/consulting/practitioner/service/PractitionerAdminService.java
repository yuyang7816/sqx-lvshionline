package com.sqx.app.consulting.practitioner.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerAuditBo;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerAuditInfoBo;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerAuditPageBo;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerOpsPageBo;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerOpsUpdateBo;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerShelfBo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerAuditVo;

/**
 * 管理端律师服务
 */
public interface PractitionerAdminService {

    IPage<PractitionerAuditVo> page(PractitionerAuditPageBo bo);

    PractitionerAuditVo info(PractitionerAuditInfoBo bo);

    void audit(PractitionerAuditBo bo);

    IPage<PractitionerAuditVo> opsPage(PractitionerOpsPageBo bo);

    void updateOps(PractitionerOpsUpdateBo bo);

    void updateShelf(PractitionerShelfBo bo);
}
