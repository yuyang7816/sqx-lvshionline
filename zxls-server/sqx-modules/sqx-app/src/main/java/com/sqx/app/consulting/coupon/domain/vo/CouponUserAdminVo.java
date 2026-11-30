package com.sqx.app.consulting.coupon.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CouponUserAdminVo {

    private Long id;
    private Long userId;
    private String phone;
    private String userName;
    private Long templateId;
    private String name;
    private Integer status;
    private Long lockedOrderId;
    private BigDecimal amount;
    private BigDecimal threshold;
    private Integer consultType;
    private Integer vipOnly;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expireTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
