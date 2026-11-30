package com.sqx.app.vip.order.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 我的会员信息出参（§4.13.4）
 */
@Data
public class VipMyInfoVo {

    @Schema(description = "是否有效会员")
    private Boolean isVip;

    @Schema(description = "会员到期时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expireTime;

    @Schema(description = "权益摘要文案")
    private String rightsBrief;

    @Schema(description = "当前生效套餐ID（最近一笔已支付套餐）")
    private Long planId;

    @Schema(description = "当前生效套餐名称，如月卡/季卡/年卡")
    private String planName;

    @Schema(description = "当前套餐图文咨询折扣率(0~1)")
    private BigDecimal graphicDiscountRate;

    @Schema(description = "当前套餐电话咨询折扣率(0~1)")
    private BigDecimal phoneDiscountRate;
}
