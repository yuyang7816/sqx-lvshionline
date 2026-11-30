package com.sqx.app.consulting.notice.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consulting.notice.db.mapper.NoticeMapper;
import com.sqx.app.consulting.notice.db.service.INoticeService;
import com.sqx.app.consulting.notice.domain.entity.Notice;
import org.springframework.stereotype.Service;

/**
 * 系统通知 服务实现类
 */
@Service
public class INoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements INoticeService {
}
