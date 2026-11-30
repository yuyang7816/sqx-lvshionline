package com.sqx.app.consulting.trouble.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 法律分类分页查询（§6 管理端）
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TroublePageBo extends PageParam {

    @Schema(description = "法律分类名称（模糊）")
    private String name;
}
