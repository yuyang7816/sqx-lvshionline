package com.sqx.app.consulting.notice.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class NoticeAdminPageBo extends PageParam {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "标题模糊")
    private String title;

    @Schema(description = "是否已读")
    private Integer isRead;

    @Schema(description = "事件码精确匹配")
    private String eventCode;

    @Schema(description = "事件分类：ORDER/CONSULT/VIP/COUPON/WALLET/FANS/ACCOUNT/AUDIT/FEEDBACK/SYSTEM/OTHER")
    private String eventCategory;
}
