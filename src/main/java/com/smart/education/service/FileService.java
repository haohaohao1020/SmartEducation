package com.smart.education.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smart.education.entity.FileInfo;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface FileService extends IService<FileInfo> {
    FileInfo uploadImage(MultipartFile file);
    FileInfo uploadVideo(MultipartFile file);
    Page<FileInfo> getFilePage(Integer pageNum, Integer pageSize, String fileType, Long userId);
    Map<String, Object> initChunkUpload(String fileName, Long fileSize, String fileType);
    String uploadChunk(String fileMd5, Integer chunkIndex, MultipartFile file);
    FileInfo mergeChunks(String fileMd5, String fileName, String fileType);
}
