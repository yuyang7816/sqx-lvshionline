package com.sqx.app.consulting.report.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.consulting.report.db.mapper.ReportMapper;
import com.sqx.app.consulting.report.db.service.IReportService;
import com.sqx.app.consulting.report.domain.entity.Report;
import org.springframework.stereotype.Service;

/**
 * 举报 服务实现类
 */
@Service
public class IReportServiceImpl extends ServiceImpl<ReportMapper, Report> implements IReportService {
}
