package com.sqx.app.base.file.controller;

import com.sqx.app.base.file.service.FileService;
import com.sqx.common.core.domain.Result;
import com.sqx.common.file.domain.UploadRes;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;

/**
 * 兼容旧路径：/file/upload、/alioss/upload
 */
@Tag(name = "文件（兼容）", description = "文件（兼容）")
@RestController
public class AppLegacyFileController {

    @Resource
    private FileService fileService;

    @Operation(summary = "普通文件上传（兼容）")
    @PostMapping({"/file/upload", "/alioss/upload"})
    public Result<UploadRes> upload(MultipartFile file) {
        return fileService.upload(file);
    }
}
