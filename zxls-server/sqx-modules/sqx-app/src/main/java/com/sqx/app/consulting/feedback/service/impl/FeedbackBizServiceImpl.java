package com.sqx.app.consulting.feedback.service.impl;

import com.sqx.app.base.enums.AppError;
import com.sqx.app.consulting.feedback.db.service.IFeedbackService;
import com.sqx.app.consulting.feedback.domain.bo.FeedbackSaveBo;
import com.sqx.app.consulting.feedback.domain.entity.Feedback;
import com.sqx.app.consulting.feedback.service.FeedbackBizService;
import com.sqx.common.core.exception.BizException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 意见反馈业务实现
 */
@Service
public class FeedbackBizServiceImpl implements FeedbackBizService {

    @Resource
    private IFeedbackService iFeedbackService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(FeedbackSaveBo bo, Long userId) {
        if (Objects.isNull(bo) || StringUtils.isBlank(bo.getContent())) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        String contact = StringUtils.isNotBlank(bo.getContact()) ? bo.getContact() : bo.getTitle();
        Feedback feedback = new Feedback();
        feedback.setUserId(userId);
        feedback.setContent(bo.getContent().trim());
        feedback.setContact(contact);
        feedback.setTitle(contact);
        feedback.setType(bo.getType());
        feedback.setImages(joinImages(bo.getImageUrls()));
        iFeedbackService.save(feedback);
    }

    private String joinImages(List<String> imageUrls) {
        if (imageUrls == null || imageUrls.isEmpty()) {
            return null;
        }
        return String.join(",", imageUrls);
    }
}
