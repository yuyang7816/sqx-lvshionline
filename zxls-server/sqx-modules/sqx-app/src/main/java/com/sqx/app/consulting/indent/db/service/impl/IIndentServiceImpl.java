package com.sqx.app.consulting.indent.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consulting.indent.db.mapper.IndentMapper;
import com.sqx.app.consulting.indent.db.service.IIndentService;
import com.sqx.app.consulting.indent.domain.entity.Indent;
import org.springframework.stereotype.Service;

/**
 * 咨询订单 服务实现类
 */
@Service
public class IIndentServiceImpl extends ServiceImpl<IndentMapper, Indent> implements IIndentService {
}
