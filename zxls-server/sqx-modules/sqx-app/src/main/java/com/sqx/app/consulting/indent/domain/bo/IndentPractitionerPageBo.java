package com.sqx.app.consulting.indent.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 律师累计咨询分页（§4.9.11）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class IndentPractitionerPageBo extends PageParam {

    @Schema(description = "订单状态筛选，空=全部；传 3 表示已咨询（待评价+已完成）")
    private Integer status;
}
