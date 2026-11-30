package com.sqx.app.consulting.coupon.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 管理端批量发放优惠券结果
 */
@Data
public class CouponBatchGrantVo {

    @Schema(description = "成功数量")
    private int successCount;

    @Schema(description = "失败数量")
    private int failCount;

    @Schema(description = "失败手机号及原因")
    private List<String> failDetails = new ArrayList<>();
}
