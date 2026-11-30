package com.sqx.app.base.message.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.message.domain.bo.InsertMessageBo;
import com.sqx.app.base.message.service.AppMessageService;
import com.sqx.app.base.user.db.service.IUserLogoffRequestService;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.user.domain.entity.UserLogoffRequest;
import com.sqx.common.core.exception.BizException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 用户消息服务：state=4 提交注销工单（管理端审核后执行）
 */
@Service
public class AppMessageServiceImpl implements AppMessageService {

    @Resource
    private IUserLogoffRequestService iUserLogoffRequestService;
    @Resource
    private IUserService iUserService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertMessage(Long tokenUserId, InsertMessageBo bo) {
        if (Objects.nonNull(bo.getState()) && bo.getState() == 4) {
            Long userId = Objects.nonNull(bo.getUserId()) ? bo.getUserId() : tokenUserId;
            UserEntity user = iUserService.getById(userId);
            if (user == null) {
                throw new BizException("用户不存在");
            }
            long pending = iUserLogoffRequestService.count(new LambdaQueryWrapper<UserLogoffRequest>()
                    .eq(UserLogoffRequest::getUserId, userId)
                    .eq(UserLogoffRequest::getStatus, 0));
            if (pending > 0) {
                throw new BizException("您已提交注销申请，请等待审核");
            }
            UserLogoffRequest req = new UserLogoffRequest();
            req.setUserId(userId);
            req.setPhone(StringUtils.defaultIfBlank(bo.getPhone(), user.getPhone()));
            req.setReason(StringUtils.defaultIfBlank(bo.getContent(), "我要注销账号"));
            req.setStatus(0);
            iUserLogoffRequestService.save(req);
            return;
        }
        // 非注销消息暂留扩展点
    }
}
