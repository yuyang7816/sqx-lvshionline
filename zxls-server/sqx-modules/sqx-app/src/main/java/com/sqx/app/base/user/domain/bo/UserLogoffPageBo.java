package com.sqx.app.base.user.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class UserLogoffPageBo extends PageParam {

    @Schema(description = "状态 0待审核 1已通过 2已驳回")
    private Integer status;

    @Schema(description = "手机号")
    private String phone;
}
