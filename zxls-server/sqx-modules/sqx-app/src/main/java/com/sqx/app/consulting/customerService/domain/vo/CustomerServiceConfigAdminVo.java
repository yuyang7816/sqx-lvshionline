package com.sqx.app.consulting.customerService.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 客服配置（管理端，来源 sys_config）
 */
@Data
public class CustomerServiceConfigAdminVo {

    @Schema(description = "展示类型：1电话 2客服微信码 3企业微信码")
    private Integer type;

    @Schema(description = "客服电话（type=1）")
    private String phone;

    @Schema(description = "客服微信码图片地址（type=2）")
    private String wxQrcodeUrl;

    @Schema(description = "企业微信码图片地址（type=3）")
    private String wecomQrcodeUrl;
}
