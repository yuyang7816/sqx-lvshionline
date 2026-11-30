package com.sqx.app.consulting.trouble.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 法律分类（§6 管理端）
 */
@Data
public class TroubleVo {

    @Schema(description = "法律分类ID")
    private Long id;

    @Schema(description = "父级法律分类ID，0=一级")
    private Long parentId;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "图标地址")
    private String icon;

    @Schema(description = "分类页头图URL")
    private String bannerImage;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "描述")
    private String description;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
