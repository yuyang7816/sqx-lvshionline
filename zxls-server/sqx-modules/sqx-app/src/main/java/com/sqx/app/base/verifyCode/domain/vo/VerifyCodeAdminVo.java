package com.sqx.app.base.verifyCode.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端验证码记录
 */
@Data
public class VerifyCodeAdminVo {

    @Schema(description = "id")
    private Long id;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "验证码")
    private String code;

    @Schema(description = "业务标识")
    private String bizCode;

    @Schema(description = "状态 1未使用 2已使用")
    private Integer status;

    @Schema(description = "发送状态 1成功 2失败")
    private Integer sendStatus;

    @Schema(description = "发送失败原因")
    private String failReason;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "过期时间")
    private LocalDateTime expireTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
