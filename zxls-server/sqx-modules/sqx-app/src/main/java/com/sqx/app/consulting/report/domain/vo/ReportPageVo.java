package com.sqx.app.consulting.report.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 举报列表项（用户举报中心 / 律师申诉中心）
 */
@Data
public class ReportPageVo {

    @Schema(description = "举报ID")
    private Long id;

    @Schema(description = "举报单号")
    private String reportNo;

    @Schema(description = "举报目标类型")
    private String targetType;

    @Schema(description = "举报目标业务ID")
    private Long targetId;

    @Schema(description = "举报原因编码")
    private String reasonCode;

    @Schema(description = "举报原因说明")
    private String reasonText;

    @Schema(description = "举报详细内容")
    private String content;

    @Schema(description = "举证图片")
    private List<String> imageUrls;

    @Schema(description = "举证视频")
    private List<String> videoUrls;

    @Schema(description = "处理状态")
    private Integer status;

    @Schema(description = "处理备注")
    private String handleRemark;

    @Schema(description = "是否已隐藏")
    private Integer hidden;

    @Schema(description = "申诉状态：0未申诉 1申诉中 2申诉通过 3申诉驳回")
    private Integer appealStatus;

    @Schema(description = "申诉说明")
    private String appealContent;

    @Schema(description = "申诉举证")
    private List<String> appealImageUrls;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "申诉提交时间")
    private LocalDateTime appealTime;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
