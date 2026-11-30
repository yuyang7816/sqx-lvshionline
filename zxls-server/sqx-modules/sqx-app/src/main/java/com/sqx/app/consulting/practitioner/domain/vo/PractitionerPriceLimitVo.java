package com.sqx.app.consulting.practitioner.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 律师报价上下限（来自 sys_config，缺省走代码默认值）
 */
@Data
public class PractitionerPriceLimitVo {

    @Schema(description = "图文咨询最低价")
    private BigDecimal graphicPriceMin;

    @Schema(description = "图文咨询最高价")
    private BigDecimal graphicPriceMax;

    @Schema(description = "电话咨询最低价")
    private BigDecimal phonePriceMin;

    @Schema(description = "电话咨询最高价")
    private BigDecimal phonePriceMax;
}
