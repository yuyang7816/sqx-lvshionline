package com.sqx.app.consulting.report.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.report.domain.bo.ReportAppealAuditBo;
import com.sqx.app.consulting.report.domain.bo.ReportAuditBo;
import com.sqx.app.consulting.report.domain.bo.ReportInfoBo;
import com.sqx.app.consulting.report.domain.bo.ReportPageBo;
import com.sqx.app.consulting.report.domain.vo.ReportAdminVo;

/**
 * 管理端举报处理服务（§6）
 */
public interface ReportAdminService {

    IPage<ReportAdminVo> page(ReportPageBo bo);

    ReportAdminVo info(ReportInfoBo bo);

    void audit(ReportAuditBo bo);

    void appealAudit(ReportAppealAuditBo bo);
}
