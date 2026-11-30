package com.sqx.app.vip.order.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VipExpireAdminVo {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "昵称")
    private String userName;

    @Schema(description = "适用端 1用户 2律师")
    private Integer targetRole;

    @Schema(description = "会员标记 0否 1是")
    private Integer vipFlag;

    @Schema(description = "到期时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expireTime;

    @Schema(description = "距到期天数（负数为已过期）")
    private Long daysLeft;

    @Schema(description = "监控状态 soon/expired/active")
    private String monitorStatus;
}
