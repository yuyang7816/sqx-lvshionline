package com.sqx.app.wallet.income.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 律师明细（收益入账、会员消费、提现等）
 */
@Data
public class PractitionerIncomeVo {

    @Schema(description = "标题（非订单类明细）")
    private String title;

    @Schema(description = "资金流向: 1=收入, 2=支出")
    private Integer direction;

    @Schema(description = "委托人头像")
    private String avatar;

    @Schema(description = "委托人姓名 / 展示名")
    private String name;

    @Schema(description = "性别文案")
    private String sex;

    @Schema(description = "年龄")
    private Integer age;

    @Schema(description = "类型文案")
    private String consultTypeText;

    @Schema(description = "发生时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime date;

    @Schema(description = "金额（正数）")
    private BigDecimal amount;

    @Schema(description = "关联订单ID（订单结算时有值）")
    private Long orderId;
}
