package com.sqx.app.consulting.notice.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 通知已读（§4.15.11）
 */
@Data
public class NoticeReadBo {

    @Schema(description = "通知ID")
    private Long id;

    @Schema(description = "是否全部已读")
    private Boolean all;

    @Schema(description = "全部已读时按受众过滤：user / practitioner；空=全部")
    private String audience;
}
