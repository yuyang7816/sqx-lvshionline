package com.sqx.app.base.pay.record.domain.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Data
public class PayRecordPageBo extends PageParam {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "业务类型 indent/vip/recharge")
    private String bizType;

    @Schema(description = "渠道 wallet/wx/ali")
    private String channel;

    @Schema(description = "1支付 2退款")
    private Integer recordType;

    @Schema(description = "1处理中 2成功 3失败")
    private Integer status;

    @Schema(description = "商户订单号")
    private String orderNo;

    @Schema(description = "明细角色: 1=用户明细, 2=律师明细")
    private Integer detailRole;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间起（含）")
    private LocalDateTime createTimeStart;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间止（不含）")
    private LocalDateTime createTimeEnd;
}
