package com.sqx.app.consulting.coupon.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券模板 VO（§6 管理端）
 */
@Data
public class CouponTemplateVo {

    @Schema(description = "券模板ID")
    private Long id;

    @Schema(description = "优惠券名称")
    private String name;

    @Schema(description = "面额")
    private BigDecimal amount;

    @Schema(description = "使用门槛")
    private BigDecimal threshold;

    @Schema(description = "适用咨询类型：0全部 1图文 2电话")
    private Integer consultType;

    @Schema(description = "是否用户会员专属：0否 1是")
    private Integer vipOnly;

    @Schema(description = "说明")
    private String description;

    @Schema(description = "使用规则")
    private String useRule;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "可领取/生效开始时间")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "可领取/生效结束时间")
    private LocalDateTime endTime;

    @Schema(description = "总库存")
    private Integer totalStock;

    @Schema(description = "已发放数量")
    private Integer receivedCount;

    @Schema(description = "每人限领数量")
    private Integer perUserLimit;

    @Schema(description = "状态：0停用 1启用")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
