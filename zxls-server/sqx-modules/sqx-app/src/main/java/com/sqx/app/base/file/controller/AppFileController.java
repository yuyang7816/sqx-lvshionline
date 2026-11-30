package com.sqx.app.base.file.controller;

import com.sqx.app.base.file.domain.vo.FileUploadVo;
import com.sqx.app.base.file.service.FileService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;

/**
 * App 标准文件上传
 */
@Tag(name = "用户端-文件上传", description = "用户端-文件上传")
@RestController
@RequestMapping("/app/file")
public class AppFileController {

    @Resource
    private FileService fileService;

    @Operation(summary = "文件上传")
    @PostMapping("upload")
    public Result<FileUploadVo> upload(MultipartFile file) {
        return fileService.uploadApp(file);
    }
}
