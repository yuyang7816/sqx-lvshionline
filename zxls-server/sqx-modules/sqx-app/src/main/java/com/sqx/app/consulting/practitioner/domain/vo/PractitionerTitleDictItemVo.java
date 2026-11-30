package com.sqx.app.consulting.practitioner.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 职称字典项 VO
 */
@Data
public class PractitionerTitleDictItemVo {

    @Schema(description = "职称编码")
    private String code;

    @Schema(description = "职称名称")
    private String name;
}
