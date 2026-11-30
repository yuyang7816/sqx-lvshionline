package com.sqx.app.consulting.consultingProfile.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 新增当事人档案返回（§4.6.2）
 */
@Data
public class ConsultingProfileSaveVo {

    @Schema(description = "新建档案ID")
    private Long id;
}
