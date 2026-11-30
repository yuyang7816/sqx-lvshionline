package com.sqx.app.consulting.consultingProfile.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 当事人档案详情（§4.6.5）
 */
@Data
public class ConsultingProfileInfoBo {

    @Schema(description = "档案ID")
    private Long id;
}
