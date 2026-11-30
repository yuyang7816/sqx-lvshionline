package com.sqx.app.consulting.feedback.service;

import com.sqx.app.consulting.feedback.domain.bo.FeedbackSaveBo;

/**
 * 意见反馈业务服务（§4.15.9）
 */
public interface FeedbackBizService {

    void save(FeedbackSaveBo bo, Long userId);
}
