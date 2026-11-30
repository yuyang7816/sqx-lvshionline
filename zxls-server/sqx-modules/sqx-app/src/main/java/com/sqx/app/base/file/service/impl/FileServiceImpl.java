package com.sqx.app.base.file.service.impl;

import com.sqx.app.base.file.domain.vo.FileUploadVo;
import com.sqx.app.base.file.service.FileService;
import com.sqx.common.core.domain.Result;
import com.sqx.common.file.domain.UploadRes;
import com.sqx.common.file.factory.FileStorageFactory;
import com.sqx.common.file.storage.IFileStorage;
import com.sqx.common.redis.utils.ConfigUtil;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传服务
 */
@Service
public class FileServiceImpl implements FileService {

    @Override
    public Result<UploadRes> upload(MultipartFile file) {
        UploadRes uploadRes = doUpload(file);
        return Result.success(uploadRes);
    }

    @Override
    public Result<FileUploadVo> uploadApp(MultipartFile file) {
        UploadRes uploadRes = doUpload(file);
        FileUploadVo vo = new FileUploadVo();
        vo.setPath(uploadRes.getPath());
        vo.setUrl(uploadRes.getPath());
        vo.setRelativePath(uploadRes.getRelativePath());
        vo.setExtension(uploadRes.getExtension());
        vo.setSize(uploadRes.getSize());
        return Result.success(vo);
    }

    private UploadRes doUpload(MultipartFile file) {
        String fileStorageType = ConfigUtil.getConfigValue("file_storage_type");
        IFileStorage fileStorage = FileStorageFactory.getFileStorage(fileStorageType);
        return fileStorage.upload(file);
    }
}
