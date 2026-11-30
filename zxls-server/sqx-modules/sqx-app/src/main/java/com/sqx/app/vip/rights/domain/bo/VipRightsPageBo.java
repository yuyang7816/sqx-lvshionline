package com.sqx.app.vip.rights.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-08-07 16:56:11
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class VipRightsPageBo extends PageParam {

    @Schema(description = "适用端：1用户端 2律师端")
    private Integer targetRole;
}
