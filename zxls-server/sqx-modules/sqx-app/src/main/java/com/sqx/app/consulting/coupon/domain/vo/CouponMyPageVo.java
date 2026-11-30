package com.sqx.app.consulting.coupon.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 我的优惠券 VO（§4.7.1）
 */
@Data
public class CouponMyPageVo {

    @Schema(description = "用户券ID")
    private Long id;

    @Schema(description = "优惠券名称")
    private String name;

    @Schema(description = "面额")
    private BigDecimal amount;

    @Schema(description = "使用门槛")
    private BigDecimal thresholdAmount;

    @Schema(description = "生效开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @Schema(description = "过期时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @Schema(description = "状态：0未使用 1已使用 2已过期 3已作废")
    private Integer status;

    @Schema(description = "说明")
    private String description;

    @Schema(description = "使用规则")
    private String useRule;

    @Schema(description = "是否用户会员专属：0否 1是")
    private Integer vipOnly;
}
