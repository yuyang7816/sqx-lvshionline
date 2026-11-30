package com.sqx.app.consulting.evaluate.domain.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 律师「我的评价」分页（§4.5.4）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PractitionerCommentPageBo extends PageParam {

    @Schema(description = "筛选 all=全部 good=好评(≥4) bad=中差评(≤3)")
    private String filter = "all";

    @Schema(description = "快捷时间：yesterday=昨天一整天（Asia/Shanghai，左闭右开）")
    private String range;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "评价时间起（含）")
    private LocalDateTime createTimeStart;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "评价时间止（不含）")
    private LocalDateTime createTimeEnd;
}
