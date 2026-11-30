package com.sqx.app.consulting.evaluate.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.evaluate.domain.bo.EvaluateAdminInfoBo;
import com.sqx.app.consulting.evaluate.domain.bo.EvaluateAdminPageBo;
import com.sqx.app.consulting.evaluate.domain.bo.EvaluateAdminVisibleBo;
import com.sqx.app.consulting.evaluate.domain.vo.EvaluateAdminVo;

/**
 * 管理端评价服务
 */
public interface EvaluateAdminService {

    IPage<EvaluateAdminVo> page(EvaluateAdminPageBo bo);

    EvaluateAdminVo info(EvaluateAdminInfoBo bo);

    void updateVisible(EvaluateAdminVisibleBo bo);
}
