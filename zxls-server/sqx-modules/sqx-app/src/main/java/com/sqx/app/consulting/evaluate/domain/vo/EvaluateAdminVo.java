package com.sqx.app.consulting.evaluate.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端评价 VO
 */
@Data
public class EvaluateAdminVo {

    @Schema(description = "评价ID")
    private Long id;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户昵称")
    private String userName;

    @Schema(description = "律师ID")
    private Long practitionerId;

    @Schema(description = "律师姓名")
    private String practitionerName;

    @Schema(description = "评分 1-5")
    private Integer star;

    @Schema(description = "评价标签")
    private String tags;

    @Schema(description = "评价内容")
    private String content;

    @Schema(description = "咨询类型")
    private Integer consultType;

    @Schema(description = "是否展示：0隐藏 1展示")
    private Integer visible;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
