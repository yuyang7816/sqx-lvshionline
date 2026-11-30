package com.sqx.app.consulting.prescription.service;

import com.sqx.app.consulting.prescription.domain.bo.PrescriptionSaveBo;
import com.sqx.app.consulting.prescription.domain.vo.PrescriptionInfoVo;
import com.sqx.app.consulting.prescription.domain.vo.PrescriptionSaveVo;

/**
 * 开处方业务（§4.12）
 */
public interface PrescriptionBizService {

    /**
     * 保存处方（仅律师、咨询中）
     */
    PrescriptionSaveVo save(PrescriptionSaveBo bo, Long userId);

    /**
     * 按订单查处方详情；无处方返回 null
     */
    PrescriptionInfoVo getInfoByIndentId(Long indentId, Long userId);
}
