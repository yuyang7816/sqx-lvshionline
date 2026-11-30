package com.sqx.app.consulting.evaluate.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评价列表 VO（§4.5.1 / §4.5.4）
 */
@Data
public class EvaluateCommentVo {

    @Schema(description = "评价ID")
    private Long id;

    @Schema(description = "用户头像")
    private String userAvatar;

    @Schema(description = "用户昵称（脱敏）")
    private String userName;

    @Schema(description = "是否VIP")
    private Boolean isVip;

    @Schema(description = "评分 1-5")
    private Integer star;

    @Schema(description = "满意度（前端兼容字段）")
    private Integer satisfactionFlag;

    @Schema(description = "评价标签")
    private String tags;

    @Schema(description = "评价内容")
    private String content;

    @Schema(description = "咨询类型 1图文 2电话")
    private Integer consultType;

    @Schema(description = "评价时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
