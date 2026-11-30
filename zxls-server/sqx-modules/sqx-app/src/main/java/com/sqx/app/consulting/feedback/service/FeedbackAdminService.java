package com.sqx.app.consulting.feedback.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.feedback.domain.bo.FeedbackAdminHandleBo;
import com.sqx.app.consulting.feedback.domain.bo.FeedbackAdminInfoBo;
import com.sqx.app.consulting.feedback.domain.bo.FeedbackAdminPageBo;
import com.sqx.app.consulting.feedback.domain.vo.FeedbackAdminVo;

/**
 * 管理端意见反馈服务
 */
public interface FeedbackAdminService {

    IPage<FeedbackAdminVo> page(FeedbackAdminPageBo bo);

    FeedbackAdminVo info(FeedbackAdminInfoBo bo);

    void handle(FeedbackAdminHandleBo bo);
}
