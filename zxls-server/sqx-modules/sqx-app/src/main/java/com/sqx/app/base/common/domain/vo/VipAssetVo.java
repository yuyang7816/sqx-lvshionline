package com.sqx.app.base.common.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 会员品牌图（来自 sys_config，前端不写死 URL）
 */
@Data
public class VipAssetVo {

    @Schema(description = "VIP 品牌皇冠图标")
    private String brandIcon;

    @Schema(description = "VIP 角标图标")
    private String badgeIcon;

    @Schema(description = "VIP 卡片背景")
    private String cardBg;
}
