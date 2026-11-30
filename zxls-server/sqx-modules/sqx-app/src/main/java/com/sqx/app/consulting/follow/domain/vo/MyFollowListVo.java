package com.sqx.app.consulting.follow.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.sqx.app.consulting.practitioner.domain.vo.PractitionerTroubleTagVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 我的关注列表卡片（§4.4.2，含 uniapp followList 兼容字段）
 */
@Data
public class MyFollowListVo {

    @Schema(description = "律师ID")
    private Long id;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "姓名（uniapp 兼容 practitionerName）")
    private String practitionerName;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "头像（uniapp 兼容 practitionerAvatar）")
    private String practitionerAvatar;

    @Schema(description = "在线状态 0离线 1在线")
    private Integer onlineStatus;

    @Schema(description = "从业年限")
    private Integer workYears;

    @Schema(description = "从业年限（uniapp 兼容 licenseYear）")
    private Integer licenseYear;

    @Schema(description = "关注数")
    private Long followCount;

    @Schema(description = "服务人数")
    private Integer serviceCount;

    @Schema(description = "服务人数（uniapp 兼容 served）")
    private Integer served;

    @Schema(description = "综合评分")
    private BigDecimal score;

    @Schema(description = "综合评分（uniapp 兼容 finalScore）")
    private BigDecimal finalScore;

    @Schema(description = "职称文案")
    private String professionalTitle;

    @Schema(description = "擅长领域标签")
    private List<PractitionerTroubleTagVo> troubles;

    @Schema(description = "关注时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime followTime;
}
