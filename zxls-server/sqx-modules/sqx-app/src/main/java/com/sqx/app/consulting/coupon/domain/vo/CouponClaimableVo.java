package com.sqx.app.consulting.coupon.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户端可领取优惠券模板
 */
@Data
public class CouponClaimableVo {

    @Schema(description = "券模板ID")
    private Long couponTemplateId;

    @Schema(description = "优惠券名称")
    private String name;

    @Schema(description = "面额")
    private BigDecimal amount;

    @Schema(description = "使用门槛")
    private BigDecimal thresholdAmount;

    @Schema(description = "说明")
    private String description;

    @Schema(description = "使用规则")
    private String useRule;

    @Schema(description = "是否用户会员专属：0否 1是")
    private Integer vipOnly;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "生效开始时间")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "生效结束时间")
    private LocalDateTime endTime;

    @Schema(description = "剩余库存")
    private Integer remainStock;

    @Schema(description = "是否可领取")
    private Boolean claimable;

    @Schema(description = "不可领取原因")
    private String reason;
}
