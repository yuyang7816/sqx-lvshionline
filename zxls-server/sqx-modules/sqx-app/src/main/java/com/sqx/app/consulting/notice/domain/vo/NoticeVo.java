package com.sqx.app.consulting.notice.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统通知列表项
 */
@Data
public class NoticeVo {

    @Schema(description = "通知ID")
    private Long id;

    @Schema(description = "接收用户ID")
    private Long userId;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "业务事件码")
    private String eventCode;

    @Schema(description = "事件分类码")
    private String eventCategory;

    @Schema(description = "事件分类名称")
    private String eventCategoryText;

    @Schema(description = "事件标题（模板标题）")
    private String eventTitle;

    @Schema(description = "关联业务ID")
    private Long dataId;

    @Schema(description = "跳转路径")
    private String url;

    @Schema(description = "是否已读：0未读 1已读")
    private Integer isRead;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
