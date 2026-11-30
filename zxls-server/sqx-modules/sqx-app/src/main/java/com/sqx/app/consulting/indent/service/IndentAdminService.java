package com.sqx.app.consulting.indent.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.indent.domain.bo.IndentAdminForceActionBo;
import com.sqx.app.consulting.indent.domain.bo.IndentAdminInfoBo;
import com.sqx.app.consulting.indent.domain.bo.IndentAdminPageBo;
import com.sqx.app.consulting.indent.domain.bo.IndentAdminRemarkBo;
import com.sqx.app.consulting.indent.domain.bo.IndentAdminSettleBo;
import com.sqx.app.consulting.indent.domain.bo.IndentRefundAuditBo;
import com.sqx.app.consulting.indent.domain.bo.IndentRefundInfoBo;
import com.sqx.app.consulting.indent.domain.bo.IndentRefundPageBo;
import com.sqx.app.consulting.indent.domain.vo.IndentAdminVo;
import com.sqx.app.consulting.indent.domain.vo.IndentRefundAuditVo;

/**
 * 管理端订单服务
 */
public interface IndentAdminService {

    IPage<IndentRefundAuditVo> refundPage(IndentRefundPageBo bo);

    IndentRefundAuditVo refundInfo(IndentRefundInfoBo bo);

    void refundAudit(IndentRefundAuditBo bo);

    IPage<IndentAdminVo> page(IndentAdminPageBo bo);

    IndentAdminVo info(IndentAdminInfoBo bo);

    void updateRemark(IndentAdminRemarkBo bo);

    void forceAction(IndentAdminForceActionBo bo);

    /**
     * 对已完成但未结算订单执行补结算（钱包入账 + 分佣，幂等）
     */
    void retrySettle(IndentAdminSettleBo bo);
}
