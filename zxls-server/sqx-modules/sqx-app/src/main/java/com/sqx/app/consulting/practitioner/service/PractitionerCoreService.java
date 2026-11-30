package com.sqx.app.consulting.practitioner.service;

import com.sqx.app.consulting.practitioner.domain.bo.PractitionerApplyBo;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerInfoBo;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerOnlineStatusBo;
import com.sqx.app.consulting.practitioner.domain.bo.PractitionerPriceUpdateBo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerApplyVo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerInfoVo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerMyApplyVo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerMyStatusVo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerTitleDictGroupVo;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerWorkbenchSummaryVo;

import java.util.List;

/**
 * 律师详情 / 入驻 / 工作台服务
 */
public interface PractitionerCoreService {

    PractitionerInfoVo info(PractitionerInfoBo bo, Long userId);

    PractitionerApplyVo apply(PractitionerApplyBo bo, Long userId);

    /**
     * 已通过审核的律师更新图文/电话报价
     */
    void updatePrice(PractitionerPriceUpdateBo bo, Long userId);

    PractitionerMyStatusVo myStatus(Long userId);

    /**
     * 我的入驻申请详情（用于入驻表单回填）
     */
    PractitionerMyApplyVo myApply(Long userId);

    List<PractitionerTitleDictGroupVo> titleDict();

    PractitionerWorkbenchSummaryVo workbenchSummary(Long userId);

    void updateOnlineStatus(PractitionerOnlineStatusBo bo, Long userId);
}
