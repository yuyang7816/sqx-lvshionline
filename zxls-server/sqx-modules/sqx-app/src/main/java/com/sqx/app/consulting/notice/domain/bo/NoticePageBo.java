package com.sqx.app.consulting.notice.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统通知分页（§4.15.10）
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class NoticePageBo extends PageParam {

    @Schema(description = "通知类型，默认系统通知")
    private String type;

    @Schema(description = "受众视角：user 用户端 / practitioner 律师端；空=全部")
    private String audience;
}
