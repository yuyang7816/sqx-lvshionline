package com.sqx.app.consulting.coupon.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 管理端批量发放优惠券
 */
@Data
public class CouponBatchGrantBo {

    @NotNull(message = "模板ID不能为空")
    @Schema(description = "券模板ID")
    private Long templateId;

    @Schema(description = "用户手机号列表")
    private List<String> phones;

    @Schema(description = "用户手机号文本（逗号/换行/分号分隔）")
    private String phonesText;
}
