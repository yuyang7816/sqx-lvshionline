package com.sqx.app.consulting.report.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 举报（report）
 */
@Getter
@Setter
@TableName("report")
@Schema(name = "Report", description = "举报")
public class Report implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "举报ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "举报单号")
    @TableField("report_no")
    private String reportNo;

    @Schema(description = "举报人用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "举报目标类型")
    @TableField("target_type")
    private String targetType;

    @Schema(description = "举报目标业务ID")
    @TableField("target_id")
    private Long targetId;

    @Schema(description = "举报原因编码")
    @TableField("reason_code")
    private String reasonCode;

    @Schema(description = "举报原因说明")
    @TableField("reason_text")
    private String reasonText;

    @Schema(description = "举报原因（兼容字段）")
    @TableField("reason")
    private String reason;

    @Schema(description = "举报详细内容")
    @TableField("content")
    private String content;

    @Schema(description = "举证图片，逗号分隔")
    @TableField("images")
    private String images;

    @Schema(description = "举证视频，逗号分隔")
    @TableField("videos")
    private String videos;

    @Schema(description = "处理状态")
    @TableField("status")
    private Integer status;

    @Schema(description = "处理备注")
    @TableField("handle_remark")
    private String handleRemark;

    @Schema(description = "是否隐藏：0否 1申诉通过后隐藏")
    @TableField("hidden")
    private Integer hidden;

    @Schema(description = "申诉状态：0未申诉 1申诉中 2申诉通过 3申诉驳回")
    @TableField("appeal_status")
    private Integer appealStatus;

    @Schema(description = "申诉说明")
    @TableField("appeal_content")
    private String appealContent;

    @Schema(description = "申诉举证，逗号分隔")
    @TableField("appeal_images")
    private String appealImages;

    @Schema(description = "申诉提交时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("appeal_time")
    private LocalDateTime appealTime;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
