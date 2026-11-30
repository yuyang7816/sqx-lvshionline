package com.sqx.app.consulting.evaluate.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 字典项 VO（§4.5.3，兼容前端 evaluate.vue 的 value 字段）
 */
@Data
public class DictItemVo {

    @Schema(description = "字典值（前端 evaluate.vue 使用）")
    private String value;

    @Schema(description = "字典标签")
    private String dictLabel;

    @Schema(description = "字典值")
    private String dictValue;
}
