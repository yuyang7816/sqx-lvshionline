package com.sqx.app.base.common.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 协议内容 VO（对齐前端 xieyi.vue 读取 data.value）
 */
@Data
public class AgreementVo {

    @Schema(description = "协议 type（sys_config.param_key）")
    private String type;

    @Schema(description = "协议富文本内容")
    private String value;

    @Schema(description = "协议名称（sys_config.remark）")
    private String name;
}
