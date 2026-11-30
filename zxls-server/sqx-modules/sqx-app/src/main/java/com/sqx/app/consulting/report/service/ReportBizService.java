package com.sqx.app.consulting.report.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.report.domain.bo.ReportAppealBo;
import com.sqx.app.consulting.report.domain.bo.ReportMyPageBo;
import com.sqx.app.consulting.report.domain.bo.ReportPublicPageBo;
import com.sqx.app.consulting.report.domain.bo.ReportSaveBo;
import com.sqx.app.consulting.report.domain.vo.ReportPageVo;
import com.sqx.app.consulting.report.domain.vo.ReportPublicVo;
import com.sqx.app.consulting.report.domain.vo.ReportSaveVo;

/**
 * 举报业务服务
 */
public interface ReportBizService {

    ReportSaveVo save(ReportSaveBo bo, Long userId);

    IPage<ReportPageVo> myPage(ReportMyPageBo bo, Long userId);

    /** 律师申诉中心：针对本人的投诉列表（含已取消公示的历史） */
    IPage<ReportPageVo> targetPage(ReportMyPageBo bo, Long userId);

    /** 用户端律师详情：投诉公示（仅未隐藏） */
    IPage<ReportPublicVo> publicPage(ReportPublicPageBo bo);

    /** 待处理/可申诉投诉数量（角标） */
    long appealPendingCount(Long userId);

    void appeal(ReportAppealBo bo, Long userId);
}
