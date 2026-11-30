package com.sqx.app.base.file.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 文件上传响应（含 path 与 url，前端兼容两种读取方式）
 */
@Data
public class FileUploadVo {

    @Schema(description = "文件访问 URL")
    private String path;

    @Schema(description = "文件访问 URL（别名）")
    private String url;

    @Schema(description = "相对路径")
    private String relativePath;

    @Schema(description = "扩展名")
    private String extension;

    @Schema(description = "文件大小")
    private Long size;
}
