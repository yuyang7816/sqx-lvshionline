package com.sqx.app.consulting.evaluate.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理端评价分页
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class EvaluateAdminPageBo extends PageParam {

    @Schema(description = "关键词（评价内容）")
    private String keyword;

    @Schema(description = "律师ID")
    private Long practitionerId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "是否展示：0隐藏 1展示")
    private Integer visible;
}
