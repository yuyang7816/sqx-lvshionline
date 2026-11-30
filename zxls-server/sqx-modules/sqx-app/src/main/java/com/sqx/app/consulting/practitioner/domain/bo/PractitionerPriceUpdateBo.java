package com.sqx.app.consulting.practitioner.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 已入驻律师更新报价
 */
@Data
public class PractitionerPriceUpdateBo {

    @NotNull(message = "请填写图文咨询价格")
    @Schema(description = "图文咨询价格")
    private BigDecimal graphicPrice;

    @NotNull(message = "请填写电话咨询价格")
    @Schema(description = "电话咨询价格")
    private BigDecimal phonePrice;
}
