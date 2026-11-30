package com.sqx.app.consulting.consultingProfile.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端当事人档案 VO（明文）
 */
@Data
public class ConsultingProfileAdminVo {

    @Schema(description = "档案ID")
    private Long id;

    @Schema(description = "所属用户ID")
    private Long userId;

    @Schema(description = "账号用户昵称")
    private String userName;

    @Schema(description = "当事人姓名")
    private String name;

    @Schema(description = "性别")
    private Integer sex;

    @Schema(description = "年龄")
    private Integer age;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "与账号用户关系")
    private String relation;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
