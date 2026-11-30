package com.sqx.app.consulting.follow.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consulting.follow.db.mapper.UserFollowMapper;
import com.sqx.app.consulting.follow.db.service.IUserFollowService;
import com.sqx.app.consulting.follow.domain.entity.UserFollow;
import org.springframework.stereotype.Service;

/**
 * 用户关注 DB 服务实现
 */
@Service
public class IUserFollowServiceImpl extends ServiceImpl<UserFollowMapper, UserFollow> implements IUserFollowService {
}
