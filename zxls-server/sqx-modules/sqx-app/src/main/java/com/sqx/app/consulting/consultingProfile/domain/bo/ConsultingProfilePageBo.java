package com.sqx.app.consulting.consultingProfile.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 当事人档案分页（§4.6.1）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ConsultingProfilePageBo extends PageParam {
}
