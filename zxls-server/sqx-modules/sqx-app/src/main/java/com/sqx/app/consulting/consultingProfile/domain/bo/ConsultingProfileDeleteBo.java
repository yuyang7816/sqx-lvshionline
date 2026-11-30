package com.sqx.app.consulting.consultingProfile.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 删除当事人档案（§4.6.4）
 */
@Data
public class ConsultingProfileDeleteBo {

    @Schema(description = "档案ID")
    private Long id;

    @Schema(description = "档案ID列表（批量删除）")
    private List<Long> ids;
}
