package com.sqx.app.consulting.coupon.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 优惠券模板详情/删除（§6 管理端）
 */
@Data
public class CouponTemplateInfoBo {

    @NotNull(message = "模板ID不能为空")
    @Schema(description = "券模板ID")
    private Long id;
}
