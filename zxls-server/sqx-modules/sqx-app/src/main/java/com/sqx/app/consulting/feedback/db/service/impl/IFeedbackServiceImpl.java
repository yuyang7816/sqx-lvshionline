package com.sqx.app.consulting.feedback.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consulting.feedback.db.mapper.FeedbackMapper;
import com.sqx.app.consulting.feedback.db.service.IFeedbackService;
import com.sqx.app.consulting.feedback.domain.entity.Feedback;
import org.springframework.stereotype.Service;

/**
 * 意见反馈 DB 服务实现
 */
@Service
public class IFeedbackServiceImpl extends ServiceImpl<FeedbackMapper, Feedback> implements IFeedbackService {
}
