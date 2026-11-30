package com.sqx.app.base.user.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.base.user.db.mapper.UserLogoffRequestMapper;
import com.sqx.app.base.user.db.service.IUserLogoffRequestService;
import com.sqx.app.base.user.domain.entity.UserLogoffRequest;
import org.springframework.stereotype.Service;

@Service
public class IUserLogoffRequestServiceImpl extends ServiceImpl<UserLogoffRequestMapper, UserLogoffRequest>
        implements IUserLogoffRequestService {
}
