package com.sqx.app.consulting.report.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.user.enums.UserStatus;
import com.sqx.app.consulting.notice.support.SystemNoticePublisher;
import com.sqx.app.consulting.practitioner.db.service.IPractitionerService;
import com.sqx.app.consulting.practitioner.domain.entity.Practitioner;
import com.sqx.app.consulting.report.db.service.IReportService;
import com.sqx.app.consulting.report.domain.bo.ReportAppealAuditBo;
import com.sqx.app.consulting.report.domain.bo.ReportAuditBo;
import com.sqx.app.consulting.report.domain.bo.ReportInfoBo;
import com.sqx.app.consulting.report.domain.bo.ReportPageBo;
import com.sqx.app.consulting.report.domain.entity.Report;
import com.sqx.app.consulting.report.domain.vo.ReportAdminVo;
import com.sqx.app.consulting.report.service.ReportAdminService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 管理端举报处理服务实现
 */
@Service
public class ReportAdminServiceImpl implements ReportAdminService {

    private static final int STATUS_PENDING = 0;
    private static final int STATUS_PROCESSED = 1;
    private static final int STATUS_REJECTED = 2;
    private static final int APPEAL_PENDING = 1;
    private static final int APPEAL_APPROVED = 2;
    private static final int APPEAL_REJECTED = 3;

    @Resource
    private IReportService iReportService;
    @Resource
    private IUserService iUserService;
    @Resource
    private IPractitionerService iPractitionerService;
    @Resource
    private SystemNoticePublisher systemNoticePublisher;

    @Override
    public IPage<ReportAdminVo> page(ReportPageBo bo) {
        Page<Report> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(bo.getReportNo())) {
            wrapper.like(Report::getReportNo, bo.getReportNo().trim());
        }
        if (StringUtils.isNotBlank(bo.getTargetType())) {
            wrapper.eq(Report::getTargetType, bo.getTargetType().trim());
        }
        if (bo.getStatus() != null) {
            wrapper.eq(Report::getStatus, bo.getStatus());
        }
        if (bo.getAppealStatus() != null) {
            wrapper.eq(Report::getAppealStatus, bo.getAppealStatus());
        }
        if (bo.getHidden() != null) {
            wrapper.eq(Report::getHidden, bo.getHidden());
        }
        wrapper.orderByDesc(Report::getCreateTime);

        IPage<Report> entityPage = iReportService.page(page, wrapper);
        Map<Long, UserEntity> userMap = loadUserMap(entityPage.getRecords());
        List<ReportAdminVo> voList = entityPage.getRecords().stream()
                .map(report -> toVo(report, userMap.get(report.getUserId())))
                .collect(Collectors.toCollection(ArrayList::new));
        return PageUtil.copyPage(entityPage, voList);
    }

    @Override
    public ReportAdminVo info(ReportInfoBo bo) {
        Report report = requireReport(bo.getId());
        UserEntity user = iUserService.getById(report.getUserId());
        return toVo(report, user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(ReportAuditBo bo) {
        Report report = requireReport(bo.getId());
        if (!Objects.equals(report.getStatus(), STATUS_PENDING)) {
            throw new BizException("该举报已处理，不可重复审核");
        }
        if (!Objects.equals(bo.getStatus(), STATUS_PROCESSED) && !Objects.equals(bo.getStatus(), STATUS_REJECTED)) {
            throw new BizException("处理状态无效");
        }
        Report update = new Report();
        update.setId(report.getId());
        update.setStatus(bo.getStatus());
        update.setHandleRemark(StringUtils.trimToNull(bo.getHandleRemark()));
        iReportService.updateById(update);

        String handleRemark = StringUtils.defaultIfBlank(bo.getHandleRemark(),
                Objects.equals(bo.getStatus(), STATUS_PROCESSED) ? "投诉已处理" : "投诉未成立");
        String targetDesc = "举报单 " + StringUtils.defaultString(report.getReportNo());
        systemNoticePublisher.notifyComplaintResult(report.getUserId(), targetDesc, handleRemark, report.getId());

        if (Boolean.TRUE.equals(bo.getBanUser()) && "user".equalsIgnoreCase(report.getTargetType())
                && report.getTargetId() != null) {
            UserEntity userUpdate = new UserEntity();
            userUpdate.setUserId(report.getTargetId());
            userUpdate.setStatus(UserStatus.DISABLE.getCode());
            iUserService.updateById(userUpdate);
            systemNoticePublisher.notifyComplaintResult(report.getTargetId(), targetDesc,
                    "账号因投诉被限制：" + handleRemark, report.getId());
        }
        if (Boolean.TRUE.equals(bo.getUnshelfPractitioner()) && "practitioner".equalsIgnoreCase(report.getTargetType())
                && report.getTargetId() != null) {
            Practitioner practitionerUpdate = new Practitioner();
            practitionerUpdate.setId(report.getTargetId());
            practitionerUpdate.setShelfStatus(0);
            iPractitionerService.updateById(practitionerUpdate);
            Practitioner practitioner = iPractitionerService.getById(report.getTargetId());
            if (practitioner != null && practitioner.getUserId() != null) {
                systemNoticePublisher.notifyPractitionerFrozen(practitioner.getUserId(),
                        "因投诉处理被下架：" + handleRemark);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void appealAudit(ReportAppealAuditBo bo) {
        Report report = requireReport(bo.getId());
        if (!Objects.equals(report.getAppealStatus(), APPEAL_PENDING)) {
            throw new BizException("当前无待审申诉");
        }
        if (!Objects.equals(bo.getAppealStatus(), APPEAL_APPROVED)
                && !Objects.equals(bo.getAppealStatus(), APPEAL_REJECTED)) {
            throw new BizException("申诉处理状态无效");
        }
        Report update = new Report();
        update.setId(report.getId());
        update.setAppealStatus(bo.getAppealStatus());
        if (StringUtils.isNotBlank(bo.getHandleRemark())) {
            update.setHandleRemark(bo.getHandleRemark().trim());
        }
        if (Objects.equals(bo.getAppealStatus(), APPEAL_APPROVED)) {
            // 申诉通过后隐藏投诉，他人不可见
            update.setHidden(1);
            if (Objects.equals(report.getStatus(), STATUS_PENDING)) {
                update.setStatus(STATUS_REJECTED);
            }
        }
        iReportService.updateById(update);

        Long practitionerUserId = null;
        if ("practitioner".equalsIgnoreCase(report.getTargetType()) && report.getTargetId() != null) {
            practitionerUserId = systemNoticePublisher.resolvePractitionerUserId(report.getTargetId());
        }
        String resultText = Objects.equals(bo.getAppealStatus(), APPEAL_APPROVED)
                ? StringUtils.defaultIfBlank(bo.getHandleRemark(), "申诉通过，已取消用户端投诉公示")
                : StringUtils.defaultIfBlank(bo.getHandleRemark(), "申诉未通过");
        systemNoticePublisher.notifyAppealResult(practitionerUserId, resultText, report.getId());
        if (Objects.equals(bo.getAppealStatus(), APPEAL_APPROVED)) {
            systemNoticePublisher.notifyComplaintResult(report.getUserId(),
                    "举报单 " + StringUtils.defaultString(report.getReportNo()),
                    "经申诉复核，投诉未成立", report.getId());
        }
    }

    private Report requireReport(Long id) {
        Report report = iReportService.getById(id);
        if (Objects.isNull(report)) {
            throw new BizException("举报记录不存在");
        }
        return report;
    }

    private Map<Long, UserEntity> loadUserMap(List<Report> reports) {
        if (CollectionUtils.isEmpty(reports)) {
            return Collections.emptyMap();
        }
        List<Long> userIds = reports.stream().map(Report::getUserId).distinct().collect(Collectors.toList());
        return iUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, user -> user, (a, b) -> a));
    }

    private ReportAdminVo toVo(Report report, UserEntity user) {
        ReportAdminVo vo = new ReportAdminVo();
        BeanUtils.copyProperties(report, vo);
        if (user != null) {
            vo.setUserPhone(user.getPhone());
            vo.setUserName(user.getUserName());
        }
        vo.setImageUrls(splitMedia(report.getImages()));
        vo.setVideoUrls(splitMedia(report.getVideos()));
        vo.setAppealImageUrls(splitMedia(report.getAppealImages()));
        return vo;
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
