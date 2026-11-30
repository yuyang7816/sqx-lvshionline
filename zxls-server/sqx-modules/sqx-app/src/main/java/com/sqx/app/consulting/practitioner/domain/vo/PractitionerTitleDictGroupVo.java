package com.sqx.app.consulting.practitioner.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 职称字典分组 VO
 */
@Data
public class PractitionerTitleDictGroupVo {

    @Schema(description = "分组标题")
    private String title;

    @Schema(description = "职称项列表")
    private List<PractitionerTitleDictItemVo> items;
}
