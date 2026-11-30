package com.sqx.app.consulting.follow.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 我的粉丝列表分页（§4.4.3）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PractitionerFansPageBo extends PageParam {
}
