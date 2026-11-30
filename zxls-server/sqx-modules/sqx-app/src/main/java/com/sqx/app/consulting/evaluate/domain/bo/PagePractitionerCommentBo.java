package com.sqx.app.consulting.evaluate.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * 律师评价分页（用户看，§4.5.1）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PagePractitionerCommentBo extends PageParam {

    @NotNull(message = "律师ID不能为空")
    @Schema(description = "律师ID")
    private Long practitionerId;
}
