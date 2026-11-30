package com.sqx.app.consulting.coupon.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 下单可用券出参（§4.7.2）
 */
@Data
public class CouponAvailableVo {

    @Schema(description = "可用券列表")
    private List<CouponSelectVo> available = new ArrayList<>();

    @Schema(description = "不可用券列表（含原因）")
    private List<CouponSelectVo> unavailable = new ArrayList<>();
}
