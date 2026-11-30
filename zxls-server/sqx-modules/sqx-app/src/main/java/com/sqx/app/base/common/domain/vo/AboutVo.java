package com.sqx.app.base.common.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 关于我们（§4.15.12）
 */
@Data
public class AboutVo {

    @Schema(description = "关于我们富文本内容")
    private String content;
}
