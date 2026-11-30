package com.sqx.app.consulting.coupon.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class CouponUserAdminPageBo extends PageParam {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "券模板ID")
    private Long templateId;

    @Schema(description = "状态 0未使用 1已使用 2已过期")
    private Integer status;
}
