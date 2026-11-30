package com.sqx.app.vip.order.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class VipOrderAdminPageBo extends PageParam {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "适用端 1用户 2律师")
    private Integer targetRole;

    @Schema(description = "订单状态 0待支付 1已支付 2已取消")
    private Integer orderStatus;

    @Schema(description = "订单号")
    private String orderNo;
}
