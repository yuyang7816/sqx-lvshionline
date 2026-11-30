package com.sqx.app.consulting.indent.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理端订单全量分页查询
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class IndentAdminPageBo extends PageParam {

    @Schema(description = "关键词（订单号/用户手机号）")
    private String keyword;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "订单状态 orderStatus")
    private Integer orderStatus;

    @Schema(description = "咨询类型 consultType")
    private Integer consultType;

    @Schema(description = "律师ID")
    private Long practitionerId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "结算状态：0未结算 1已结算")
    private Integer settlementStatus;
}
