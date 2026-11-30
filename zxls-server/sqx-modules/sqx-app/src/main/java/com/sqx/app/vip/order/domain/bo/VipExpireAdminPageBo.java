package com.sqx.app.vip.order.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class VipExpireAdminPageBo extends PageParam {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "适用端 1用户 2律师")
    private Integer targetRole;

    /**
     * soon=3天内到期；expired=已到期（含待清理）；active=在期且非临期
     */
    @Schema(description = "到期状态 soon/expired/active")
    private String expireStatus;
}
