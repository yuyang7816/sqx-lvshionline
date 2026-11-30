package com.sqx.app.consulting.feedback.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.consulting.feedback.db.service.IFeedbackService;
import com.sqx.app.consulting.feedback.domain.bo.FeedbackAdminHandleBo;
import com.sqx.app.consulting.feedback.domain.bo.FeedbackAdminInfoBo;
import com.sqx.app.consulting.feedback.domain.bo.FeedbackAdminPageBo;
import com.sqx.app.consulting.feedback.domain.entity.Feedback;
import com.sqx.app.consulting.feedback.domain.vo.FeedbackAdminVo;
import com.sqx.app.consulting.feedback.service.FeedbackAdminService;
import com.sqx.app.consulting.notice.support.SystemNoticePublisher;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 管理端意见反馈服务实现
 */
@Service
public class FeedbackAdminServiceImpl implements FeedbackAdminService {

    @Resource
    private IFeedbackService iFeedbackService;
    @Resource
    private IUserService iUserService;
    @Resource
    private SystemNoticePublisher systemNoticePublisher;

    @Override
    public IPage<FeedbackAdminVo> page(FeedbackAdminPageBo bo) {
        Page<Feedback> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        if (bo.getStatus() != null) {
            wrapper.eq(Feedback::getStatus, bo.getStatus());
        }
        if (bo.getType() != null) {
            wrapper.eq(Feedback::getType, bo.getType());
        }
        if (StringUtils.isNotBlank(bo.getKeyword())) {
            String keyword = bo.getKeyword().trim();
            wrapper.and(w -> w.like(Feedback::getContent, keyword)
                    .or().like(Feedback::getContact, keyword)
                    .or().like(Feedback::getTitle, keyword));
        }
        wrapper.orderByDesc(Feedback::getCreateTime);

        IPage<Feedback> entityPage = iFeedbackService.page(page, wrapper);
        return PageUtil.copyPage(entityPage, assembleVoList(entityPage.getRecords()));
    }

    @Override
    public FeedbackAdminVo info(FeedbackAdminInfoBo bo) {
        Feedback feedback = requireFeedback(bo.getId());
        List<FeedbackAdminVo> voList = assembleVoList(Collections.singletonList(feedback));
        return voList.isEmpty() ? null : voList.get(0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(FeedbackAdminHandleBo bo) {
        Feedback feedback = requireFeedback(bo.getId());
        if (bo.getStatus() != 1 && bo.getStatus() != 2) {
            throw new BizException("处理状态无效");
        }
        Feedback update = new Feedback();
        update.setId(bo.getId());
        update.setStatus(bo.getStatus());
        update.setReply(StringUtils.trimToNull(bo.getReply()));
        update.setHandleTime(LocalDateTime.now());
        iFeedbackService.updateById(update);
        systemNoticePublisher.notifyFeedbackReplied(feedback.getUserId(), feedback.getId());
    }

    private List<FeedbackAdminVo> assembleVoList(List<Feedback> records) {
        if (CollectionUtils.isEmpty(records)) {
            return Collections.emptyList();
        }
        List<Long> userIds = records.stream().map(Feedback::getUserId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, UserEntity> userMap = userIds.isEmpty() ? Collections.emptyMap()
                : iUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, u -> u, (a, b) -> a));

        List<FeedbackAdminVo> result = new ArrayList<>(records.size());
        for (Feedback feedback : records) {
            result.add(toVo(feedback, userMap.get(feedback.getUserId())));
        }
        return result;
    }

    private FeedbackAdminVo toVo(Feedback feedback, UserEntity user) {
        FeedbackAdminVo vo = new FeedbackAdminVo();
        vo.setId(feedback.getId());
        vo.setUserId(feedback.getUserId());
        vo.setTitle(feedback.getTitle());
        vo.setContent(feedback.getContent());
        vo.setContact(feedback.getContact());
        vo.setType(feedback.getType());
        vo.setStatus(feedback.getStatus());
        vo.setReply(feedback.getReply());
        vo.setHandleTime(feedback.getHandleTime());
        vo.setCreateTime(feedback.getCreateTime());
        vo.setImageUrls(splitImages(feedback.getImages()));
        if (user != null) {
            vo.setUserName(user.getUserName());
            vo.setUserPhone(user.getPhone());
        }
        return vo;
    }

    private List<String> splitImages(String images) {
        if (StringUtils.isBlank(images)) {
            return Collections.emptyList();
        }
        return Arrays.stream(images.split(","))
                .map(String::trim)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());
    }

    private Feedback requireFeedback(Long id) {
        Feedback feedback = iFeedbackService.getById(id);
        if (feedback == null) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return feedback;
    }
}
