package com.sqx.app.base.pay.record.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PayRecordVo {

    private Long id;
    private Long userId;
    private String bizType;
    private Long bizId;
    private String orderNo;
    private String refundNo;
    private String channel;
    private String channelText;
    private String tradeType;
    private Integer recordType;
    private String recordTypeText;
    private BigDecimal amount;
    private Integer status;
    private String statusText;
    private String tradeNo;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
