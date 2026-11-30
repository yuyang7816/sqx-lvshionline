package com.sqx.app.consulting.indent.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 下单预览计价入参（§4.9.1）
 */
@Data
public class IndentPreviewBo {

    @Schema(description = "律师ID")
    private Long practitionerId;

    @Schema(description = "咨询类型：1图文 2电话")
    private Integer consultType;

    @Schema(description = "优惠券ID（可选）")
    private Long couponId;
}
