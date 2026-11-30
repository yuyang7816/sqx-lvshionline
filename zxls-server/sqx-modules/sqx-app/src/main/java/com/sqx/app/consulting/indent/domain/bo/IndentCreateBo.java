package com.sqx.app.consulting.indent.domain.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 创建订单入参（§4.9.2）
 */
@Data
public class IndentCreateBo {

    @Schema(description = "律师ID")
    private Long practitionerId;

    @Schema(description = "咨询类型：1图文 2电话")
    private Integer consultType;

    @Schema(description = "当事人档案ID")
    private Long profileId;

    @Schema(description = "情况描述")
    private String description;

    @Schema(description = "图片 URL 数组")
    private List<String> imageUrls;

    @Schema(description = "预约时间（电话可选；不传则下单后与律师协商）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime appointTime;

    @Schema(description = "优惠券ID（可选）")
    private Long couponId;

    @Schema(description = "客户端幂等键")
    private String clientRequestId;
}
