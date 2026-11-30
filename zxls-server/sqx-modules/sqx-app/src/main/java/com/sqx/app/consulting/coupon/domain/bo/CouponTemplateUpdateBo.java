package com.sqx.app.consulting.coupon.domain.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 更新优惠券模板（§6 管理端）
 */
@Data
public class CouponTemplateUpdateBo {

    @NotNull(message = "模板ID不能为空")
    @Schema(description = "券模板ID")
    private Long id;

    @NotBlank(message = "优惠券名称不能为空")
    @Schema(description = "优惠券名称")
    private String name;

    @NotNull(message = "面额不能为空")
    @Schema(description = "面额")
    private BigDecimal amount;

    @Schema(description = "使用门槛金额")
    private BigDecimal threshold;

    @Schema(description = "适用咨询类型：0全部 1图文 2电话")
    private Integer consultType;

    @Schema(description = "是否用户会员专属：0否 1是")
    private Integer vipOnly;

    @Schema(description = "优惠券说明")
    private String description;

    @Schema(description = "使用规则")
    private String useRule;

    @NotNull(message = "生效开始时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "可领取/生效开始时间")
    private LocalDateTime startTime;

    @NotNull(message = "生效结束时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "可领取/生效结束时间")
    private LocalDateTime endTime;

    @NotNull(message = "总库存不能为空")
    @Schema(description = "总库存（可发放数量）")
    private Integer totalStock;

    @Schema(description = "每人限领数量")
    private Integer perUserLimit;

    @Schema(description = "状态：0停用 1启用")
    private Integer status;
}
