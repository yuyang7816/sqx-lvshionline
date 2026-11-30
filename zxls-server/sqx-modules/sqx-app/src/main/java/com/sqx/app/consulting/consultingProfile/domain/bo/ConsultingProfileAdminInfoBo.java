package com.sqx.app.consulting.consultingProfile.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 管理端当事人档案详情
 */
@Data
public class ConsultingProfileAdminInfoBo {

    @NotNull(message = "档案ID不能为空")
    @Schema(description = "档案ID")
    private Long id;
}
