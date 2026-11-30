package com.sqx.app.consulting.coupon.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 优惠券模板分页查询（§6 管理端）
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CouponTemplatePageBo extends PageParam {

    @Schema(description = "优惠券名称（模糊）")
    private String name;

    @Schema(description = "状态：0停用 1启用")
    private Integer status;

    @Schema(description = "是否用户会员专属：0否 1是")
    private Integer vipOnly;
}
