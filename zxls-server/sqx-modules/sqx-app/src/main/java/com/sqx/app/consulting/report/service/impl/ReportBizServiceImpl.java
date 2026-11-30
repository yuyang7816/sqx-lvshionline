package com.sqx.app.consulting.report.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.consulting.notice.support.SystemNoticePublisher;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import com.sqx.app.consulting.report.db.service.IReportService;
import com.sqx.app.consulting.report.domain.bo.ReportAppealBo;
import com.sqx.app.consulting.report.domain.bo.ReportMyPageBo;
import com.sqx.app.consulting.report.domain.bo.ReportPublicPageBo;
import com.sqx.app.consulting.report.domain.bo.ReportSaveBo;
import com.sqx.app.consulting.report.domain.entity.Report;
import com.sqx.app.consulting.report.domain.vo.ReportPageVo;
import com.sqx.app.consulting.report.domain.vo.ReportPublicVo;
import com.sqx.app.consulting.report.domain.vo.ReportSaveVo;
import com.sqx.app.consulting.report.service.ReportBizService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 举报业务实现
 */
@Service
public class ReportBizServiceImpl implements ReportBizService {

    private static final int STATUS_PENDING = 0;
    private static final int STATUS_PROCESSED = 1;
    private static final int STATUS_REJECTED = 2;
    private static final int APPEAL_NONE = 0;
    private static final int APPEAL_PENDING = 1;
    private static final int APPEAL_APPROVED = 2;
    private static final int APPEAL_REJECTED = 3;
    private static final int HIDDEN_NO = 0;
    private static final String TARGET_PRACTITIONER = "practitioner";

    @Resource
    private IReportService iReportService;
    @Resource
    private IPractitionerService iPractitionerService;
    @Resource
    private SystemNoticePublisher systemNoticePublisher;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReportSaveVo save(ReportSaveBo bo, Long userId) {
        validateSaveBo(bo);
        Report report = new Report();
        report.setReportNo("RP" + GenUtil.genOrderNo());
        report.setUserId(userId);
        report.setTargetType(bo.getTargetType().trim());
        report.setTargetId(bo.getTargetId());
        report.setReasonCode(bo.getReasonCode());
        report.setReasonText(bo.getReasonText().trim());
        report.setReason(bo.getReasonText().trim());
        report.setContent(StringUtils.trimToNull(bo.getContent()));
        report.setImages(joinMedia(bo.getImageUrls()));
        report.setVideos(joinMedia(bo.getVideoUrls()));
        report.setStatus(STATUS_PENDING);
        report.setHidden(HIDDEN_NO);
        report.setAppealStatus(APPEAL_NONE);
        iReportService.save(report);

        if (TARGET_PRACTITIONER.equalsIgnoreCase(report.getTargetType())) {
            Long practitionerUserId = systemNoticePublisher.resolvePractitionerUserId(report.getTargetId());
            systemNoticePublisher.notifyComplaintReceived(practitionerUserId, report.getReasonText(), report.getId());
        }

        ReportSaveVo vo = new ReportSaveVo();
        vo.setReportNo(report.getReportNo());
        return vo;
    }

    @Override
    public IPage<ReportPageVo> myPage(ReportMyPageBo bo, Long userId) {
        Page<Report> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<Report>()
                .eq(Report::getUserId, userId)
                .eq(Objects.nonNull(bo.getStatus()), Report::getStatus, bo.getStatus())
                .orderByDesc(Report::getCreateTime);
        IPage<Report> entityPage = iReportService.page(page, wrapper);
        List<ReportPageVo> voList = entityPage.getRecords().stream()
                .map(this::toPageVo)
                .collect(Collectors.toCollection(ArrayList::new));
        return PageUtil.copyPage(entityPage, voList);
    }

    @Override
    public IPage<ReportPageVo> targetPage(ReportMyPageBo bo, Long userId) {
        Practitioner practitioner = requirePractitioner(userId);
        Page<Report> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        // 律师端保留全部记录，便于查看申诉结果；用户端公示由 publicPage 按 hidden 过滤
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<Report>()
                .eq(Report::getTargetType, TARGET_PRACTITIONER)
                .eq(Report::getTargetId, practitioner.getId())
                .eq(Objects.nonNull(bo.getStatus()), Report::getStatus, bo.getStatus())
                .orderByDesc(Report::getCreateTime);
        IPage<Report> entityPage = iReportService.page(page, wrapper);
        List<ReportPageVo> voList = entityPage.getRecords().stream()
                .map(this::toPageVo)
                .collect(Collectors.toCollection(ArrayList::new));
        return PageUtil.copyPage(entityPage, voList);
    }

    @Override
    public IPage<ReportPublicVo> publicPage(ReportPublicPageBo bo) {
        if (bo == null || bo.getPractitionerId() == null) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        Page<Report> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        // 仅公示平台已处理且未被申诉通过的投诉（处理中、申诉通过的不展示）
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<Report>()
                .eq(Report::getTargetType, TARGET_PRACTITIONER)
                .eq(Report::getTargetId, bo.getPractitionerId())
                .eq(Report::getHidden, HIDDEN_NO)
                .ne(Report::getAppealStatus, APPEAL_APPROVED)
                .in(Report::getStatus, STATUS_PROCESSED, STATUS_REJECTED)
                .orderByDesc(Report::getCreateTime);
        IPage<Report> entityPage = iReportService.page(page, wrapper);
        List<ReportPublicVo> voList = entityPage.getRecords().stream()
                .map(this::toPublicVo)
                .collect(Collectors.toCollection(ArrayList::new));
        return PageUtil.copyPage(entityPage, voList);
    }

    @Override
    public long appealPendingCount(Long userId) {
        Practitioner practitioner = findPractitioner(userId);
        if (practitioner == null) {
            return 0L;
        }
        return iReportService.count(new LambdaQueryWrapper<Report>()
                .eq(Report::getTargetType, TARGET_PRACTITIONER)
                .eq(Report::getTargetId, practitioner.getId())
                .in(Report::getAppealStatus, APPEAL_NONE, APPEAL_REJECTED));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void appeal(ReportAppealBo bo, Long userId) {
        if (bo == null || bo.getId() == null || StringUtils.isBlank(bo.getContent())) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
        Practitioner practitioner = requirePractitioner(userId);
        Report report = iReportService.getById(bo.getId());
        if (report == null) {
            throw new BizException("投诉记录不存在");
        }
        if (!TARGET_PRACTITIONER.equalsIgnoreCase(report.getTargetType())
                || !Objects.equals(report.getTargetId(), practitioner.getId())) {
            throw new BizException("无权申诉该投诉");
        }
        if (Objects.equals(report.getHidden(), 1) || Objects.equals(report.getAppealStatus(), APPEAL_APPROVED)) {
            throw new BizException("该投诉已处理完毕，无需申诉");
        }
        if (Objects.equals(report.getAppealStatus(), APPEAL_PENDING)) {
            throw new BizException("申诉已提交，请等待审核");
        }
        Report update = new Report();
        update.setId(report.getId());
        update.setAppealStatus(APPEAL_PENDING);
        update.setAppealContent(bo.getContent().trim());
        update.setAppealImages(joinMedia(bo.getImageUrls()));
        update.setAppealTime(LocalDateTime.now());
        iReportService.updateById(update);
    }

    private Practitioner requirePractitioner(Long userId) {
        Practitioner practitioner = findPractitioner(userId);
        if (practitioner == null) {
            throw new BizException("仅认证律师可操作申诉中心");
        }
        return practitioner;
    }

    private Practitioner findPractitioner(Long userId) {
        if (userId == null) {
            return null;
        }
        return iPractitionerService.getOne(new LambdaQueryWrapper<Practitioner>()
                .eq(Practitioner::getUserId, userId)
                .last("LIMIT 1"));
    }

    private void validateSaveBo(ReportSaveBo bo) {
        if (Objects.isNull(bo) || StringUtils.isBlank(bo.getTargetType())
                || Objects.isNull(bo.getTargetId()) || StringUtils.isBlank(bo.getReasonText())) {
            throw new BizException(AppError.VALIDATE_FAILED);
        }
    }

    private ReportPageVo toPageVo(Report report) {
        ReportPageVo vo = new ReportPageVo();
        vo.setId(report.getId());
        vo.setReportNo(report.getReportNo());
        vo.setTargetType(report.getTargetType());
        vo.setTargetId(report.getTargetId());
        vo.setReasonCode(report.getReasonCode());
        vo.setReasonText(report.getReasonText());
        vo.setContent(report.getContent());
        vo.setImageUrls(splitMedia(report.getImages()));
        vo.setVideoUrls(splitMedia(report.getVideos()));
        vo.setStatus(report.getStatus());
        vo.setHandleRemark(report.getHandleRemark());
        vo.setHidden(report.getHidden());
        vo.setAppealStatus(report.getAppealStatus());
        vo.setAppealContent(report.getAppealContent());
        vo.setAppealImageUrls(splitMedia(report.getAppealImages()));
        vo.setAppealTime(report.getAppealTime());
        vo.setCreateTime(report.getCreateTime());
        return vo;
    }

    private ReportPublicVo toPublicVo(Report report) {
        ReportPublicVo vo = new ReportPublicVo();
        vo.setId(report.getId());
        vo.setReasonText(report.getReasonText());
        vo.setStatus(report.getStatus());
        vo.setCreateTime(report.getCreateTime());
        return vo;
    }

    private String joinMedia(List<String> urls) {
        if (urls == null || urls.isEmpty()) {
            return null;
        }
        return urls.stream()
                .filter(StringUtils::isNotBlank)
                .map(String::trim)
                .collect(Collectors.joining(","));
    }

    private List<String> splitMedia(String media) {
        if (StringUtils.isBlank(media)) {
            return Collections.emptyList();
        }
        return Arrays.stream(media.split(","))
                .map(String::trim)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());
    }
}
