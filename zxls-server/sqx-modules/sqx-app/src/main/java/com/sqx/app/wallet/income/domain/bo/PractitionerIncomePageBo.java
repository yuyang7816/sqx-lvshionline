package com.sqx.app.wallet.income.domain.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 律师订单收入分页入参
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class PractitionerIncomePageBo extends PageParam {

    @Schema(description = "快捷时间：yesterday=昨天一整天（Asia/Shanghai，左闭右开）")
    private String range;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间起（含）")
    private LocalDateTime createTimeStart;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间止（不含）")
    private LocalDateTime createTimeEnd;

    @Schema(description = "流水方向：1收入 2支出")
    private Integer direction;

    @Schema(description = "流水状态：2已完成")
    private Integer status;
}
