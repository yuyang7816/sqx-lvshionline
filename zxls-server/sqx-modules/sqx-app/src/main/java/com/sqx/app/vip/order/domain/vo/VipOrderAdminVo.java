package com.sqx.app.vip.order.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class VipOrderAdminVo {

    private Long id;
    private String orderNo;
    private Long userId;
    private String phone;
    private String userName;
    private Integer targetRole;
    private Long planId;
    private String planName;
    private Integer month;
    private BigDecimal amount;
    private String payChannel;
    private Integer orderStatus;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime payTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "用户端会员到期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime vipExpireTime;

    @Schema(description = "律师端会员到期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime practitionerVipExpireTime;

    private Integer isVip;
    private Integer practitionerIsVip;
}
