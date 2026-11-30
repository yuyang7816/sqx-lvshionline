package com.sqx.app.consulting.consultingProfile.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理端当事人档案分页
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ConsultingProfileAdminPageBo extends PageParam {

    @Schema(description = "关键词（姓名/手机）")
    private String keyword;

    @Schema(description = "所属用户ID")
    private Long userId;
}
