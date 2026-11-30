package com.sqx.app.consulting.practitioner.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理端律师运营分页
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class PractitionerOpsPageBo extends PageParam {

    @Schema(description = "关键词（姓名/手机号）")
    private String keyword;

    @Schema(description = "入驻审核状态 auditStatus，默认已通过")
    private Integer auditStatus;

    @Schema(description = "上架状态：0下架 1上架")
    private Integer shelfStatus;
}
