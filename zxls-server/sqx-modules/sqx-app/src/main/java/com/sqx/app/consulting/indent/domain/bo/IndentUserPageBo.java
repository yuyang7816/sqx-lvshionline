package com.sqx.app.consulting.indent.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户订单分页（§4.9.6）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class IndentUserPageBo extends PageParam {

    @Schema(description = "订单状态 orderStatus：空=全部；对应 Tab 0~7")
    private Integer orderStatus;
}
