package com.sqx.app.consulting.practitioner.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 律师擅长领域标签
 */
@Data
public class PractitionerTroubleTagVo {

    @Schema(description = "法律分类ID")
    private Long troubleId;

    @Schema(description = "法律分类名称")
    private String troubleName;
}
