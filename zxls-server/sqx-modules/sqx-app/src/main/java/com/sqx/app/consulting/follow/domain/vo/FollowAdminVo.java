package com.sqx.app.consulting.follow.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FollowAdminVo {

    private Long id;
    private Long userId;
    private String userName;
    private String phone;
    private String userAvatar;
    private Long practitionerId;
    private String practitionerName;
    private String practitionerAvatar;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
