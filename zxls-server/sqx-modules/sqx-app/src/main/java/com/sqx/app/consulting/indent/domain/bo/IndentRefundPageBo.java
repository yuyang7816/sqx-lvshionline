package com.sqx.app.consulting.indent.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理端退款审核分页查询
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class IndentRefundPageBo extends PageParam {

    @Schema(description = "关键词（订单号/用户手机号）")
    private String keyword;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "订单状态 orderStatus：6退款中 7已退款")
    private Integer orderStatus;
}
