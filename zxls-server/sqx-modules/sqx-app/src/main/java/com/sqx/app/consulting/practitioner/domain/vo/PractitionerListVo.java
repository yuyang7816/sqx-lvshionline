package com.sqx.app.consulting.practitioner.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 律师列表卡片（§4.2.3，含 uniapp 兼容字段）
 */
@Data
public class PractitionerListVo {

    @Schema(description = "律师ID")
    private Long id;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "姓名（兼容字段）")
    private String practitionerName;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "在线状态 0离线 1在线")
    private Integer onlineStatus;

    @Schema(description = "在线状态（uniapp 兼容字段 online）")
    private Integer online;

    @Schema(description = "从业年限")
    private Integer workYears;

    @Schema(description = "从业年限（uniapp 兼容字段 licenseYear）")
    private Integer licenseYear;

    @Schema(description = "关注数")
    private Long followCount;

    @Schema(description = "职称文案")
    private String professionalTitle;

    @Schema(description = "擅长领域标签")
    private List<PractitionerTroubleTagVo> troubles;

    @Schema(description = "擅长领域标签（uniapp 兼容字段）")
    private List<PractitionerTroubleTagVo> practitionerTroubles;

    @Schema(description = "起步价")
    private BigDecimal minPrice;

    @Schema(description = "起步价（uniapp 兼容字段 price）")
    private BigDecimal price;

    @Schema(description = "好评率（百分比）")
    private BigDecimal goodRate;

    @Schema(description = "综合评分")
    private BigDecimal finalScore;

    @Schema(description = "服务人数")
    private Integer serviceCount;

    @Schema(description = "服务人数（uniapp 兼容字段 served）")
    private Integer served;

    @Schema(description = "当前用户是否已关注（登录时返回）")
    private Boolean isFollow;

    @Schema(description = "是否律师会员（有效期内）")
    private Boolean isVip;
}
