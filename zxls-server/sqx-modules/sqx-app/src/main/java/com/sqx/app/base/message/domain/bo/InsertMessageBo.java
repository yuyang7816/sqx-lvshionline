package com.sqx.app.base.message.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 前端注销兼容入参（logOff.vue insertMessage）
 */
@Data
public class InsertMessageBo {

    @Schema(description = "消息状态，4=注销申请")
    private Integer state;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "用户ID")
    private Long userId;
}
