package com.sqx.app.consulting.practitioner.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 管理端律师上下架
 */
@Data
public class PractitionerShelfBo {

    @NotNull(message = "律师ID不能为空")
    @Schema(description = "律师ID")
    private Long id;

    @NotNull(message = "上架状态不能为空")
    @Schema(description = "上架状态：0下架 1上架")
    private Integer shelfStatus;
}
