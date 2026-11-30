package com.sqx.app.consulting.indent.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 创建订单出参（§4.9.2）
 */
@Data
public class IndentCreateVo {

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "实付金额")
    private BigDecimal payAmount;

    @Schema(description = "订单状态")
    private Integer orderStatus;

    @Schema(description = "支付截止时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expireTime;
}
