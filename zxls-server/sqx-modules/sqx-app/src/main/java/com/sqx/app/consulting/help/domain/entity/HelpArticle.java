package com.sqx.app.consulting.help.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 帮助中心文章
 */
@Getter
@Setter
@TableName("help_article")
@Schema(name = "HelpArticle", description = "帮助中心文章")
public class HelpArticle implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "帮助文章ID（helpWordId）")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "分类ID")
    @TableField("category_id")
    private Long categoryId;

    @Schema(description = "标题")
    @TableField("title")
    private String title;

    @Schema(description = "正文富文本")
    @TableField("content")
    private String content;

    @Schema(description = "排序")
    @TableField("sort")
    private Integer sort;

    @Schema(description = "状态：0停用 1启用")
    @TableField("status")
    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
