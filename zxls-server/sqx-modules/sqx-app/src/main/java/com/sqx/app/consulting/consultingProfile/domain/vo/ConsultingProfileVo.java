package com.sqx.app.consulting.consultingProfile.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 当事人档案 VO（§4.6）
 */
@Data
public class ConsultingProfileVo {

    @Schema(description = "档案ID")
    private Long id;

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
}
