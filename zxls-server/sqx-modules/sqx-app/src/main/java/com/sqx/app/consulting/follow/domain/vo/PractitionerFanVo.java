package com.sqx.app.consulting.follow.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 粉丝列表卡片（§4.4.3）
 */
@Data
public class PractitionerFanVo {

    @Schema(description = "粉丝用户ID")
    private Long userId;

    @Schema(description = "粉丝昵称")
    private String userName;

    @Schema(description = "粉丝头像")
    private String userAvatar;

    @Schema(description = "性别 1男 2女")
    private Integer sex;

    @Schema(description = "年龄")
    private Integer age;

    @Schema(description = "关注时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime followTime;

    @Schema(description = "是否会员")
    private Boolean isVip;
}
