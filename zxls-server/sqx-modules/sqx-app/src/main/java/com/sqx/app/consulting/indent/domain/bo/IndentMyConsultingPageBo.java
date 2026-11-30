package com.sqx.app.consulting.indent.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户「我的咨询」分页（§4.9.10）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class IndentMyConsultingPageBo extends PageParam {

    @Schema(description = "订单状态：空=待咨询/咨询中/待评价；或指定 1/2/3")
    private Integer status;
}
