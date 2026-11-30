package com.sqx.app.consulting.consultingProfile.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 新增当事人档案（§4.6.2）
 */
@Data
public class ConsultingProfileSaveBo {

    @Schema(description = "当事人姓名（必填）")
    private String name;

    @Schema(description = "性别（必填）")
    private Integer sex;

    @Schema(description = "年龄（必填）")
    private Integer age;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "与账号用户关系")
    private String relation;
}
