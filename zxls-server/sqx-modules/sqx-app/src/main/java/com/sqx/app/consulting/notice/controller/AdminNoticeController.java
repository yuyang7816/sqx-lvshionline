package com.sqx.app.consulting.notice.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.consulting.notice.db.service.INoticeService;
import com.sqx.app.consulting.notice.domain.bo.NoticeAdminPageBo;
import com.sqx.app.consulting.notice.domain.bo.NoticeBroadcastBo;
import com.sqx.app.consulting.notice.domain.entity.Notice;
import com.sqx.app.consulting.notice.domain.enums.SystemNoticeCategory;
import com.sqx.app.consulting.notice.domain.enums.SystemNoticeEvent;
import com.sqx.app.consulting.notice.domain.vo.NoticeVo;
import com.sqx.app.consulting.notice.support.SystemNoticePublisher;
import com.sqx.common.core.domain.Result;
import com.sqx.common.mybatis.utils.PageUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Tag(name = "管理端-系统通知", description = "C端 notice 列表与群发")
@RestController
@RequestMapping("/admin/notice")
public class AdminNoticeController {

    @Resource
    private INoticeService iNoticeService;
    @Resource
    private SystemNoticePublisher systemNoticePublisher;

    @Operation(summary = "系统通知分页")
    @PostMapping("page")
    public Result<IPage<NoticeVo>> page(@RequestBody @Validated NoticeAdminPageBo bo) {
        Page<Notice> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        if (bo.getUserId() != null) {
            wrapper.eq(Notice::getUserId, bo.getUserId());
        }
        if (StringUtils.isNotBlank(bo.getTitle())) {
            wrapper.like(Notice::getTitle, bo.getTitle().trim());
        }
        if (bo.getIsRead() != null) {
            wrapper.eq(Notice::getIsRead, bo.getIsRead());
        }
        if (StringUtils.isNotBlank(bo.getEventCode())) {
            wrapper.eq(Notice::getEventCode, bo.getEventCode().trim());
        } else if (StringUtils.isNotBlank(bo.getEventCategory())) {
            SystemNoticeCategory category = SystemNoticeCategory.fromCode(bo.getEventCategory().trim());
            List<String> codes = SystemNoticeEvent.codesOfCategory(category);
            if (codes.isEmpty()) {
                wrapper.eq(Notice::getEventCode, "__NONE__");
            } else {
                wrapper.in(Notice::getEventCode, codes);
            }
        }
        wrapper.orderByDesc(Notice::getId);
        IPage<Notice> entityPage = iNoticeService.page(page, wrapper);
        List<NoticeVo> vos = new ArrayList<>();
        for (Notice n : entityPage.getRecords()) {
            vos.add(toVo(n));
        }
        return Result.success(PageUtil.copyPage(entityPage, vos));
    }

    @Operation(summary = "群发系统通知（写入 notice，C端可见）")
    @PostMapping("broadcast")
    public Result<Void> broadcast(@RequestBody @Validated NoticeBroadcastBo bo) {
        systemNoticePublisher.broadcast(bo.getTitle(), bo.getContent(), null, bo.getUrl());
        return Result.success();
    }

    private NoticeVo toVo(Notice n) {
        NoticeVo vo = new NoticeVo();
        vo.setId(n.getId());
        vo.setUserId(n.getUserId());
        vo.setTitle(n.getTitle());
        vo.setContent(n.getContent());
        vo.setEventCode(n.getEventCode());
        vo.setDataId(n.getDataId());
        vo.setUrl(n.getUrl());
        vo.setIsRead(n.getIsRead());
        vo.setCreateTime(n.getCreateTime());
        SystemNoticeEvent event = SystemNoticeEvent.fromCode(n.getEventCode());
        if (event != null) {
            vo.setEventTitle(event.getTitle());
            if (event.getCategory() != null) {
                vo.setEventCategory(event.getCategory().getCode());
                vo.setEventCategoryText(event.getCategory().getLabel());
            }
        }
        return vo;
    }
}
