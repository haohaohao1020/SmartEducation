package com.smart.education.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smart.education.common.Result;
import com.smart.education.entity.FileInfo;
import com.smart.education.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/file")
public class FileController {

    @Autowired
    private FileService fileService;

    @PostMapping("/upload/image")
    public Result<FileInfo> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("图片文件不能为空");
        }
        FileInfo fileInfo = fileService.uploadImage(file);
        return Result.success("上传成功", fileInfo);
    }

    @PostMapping("/upload/video")
    public Result<FileInfo> uploadVideo(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("视频文件不能为空");
        }
        FileInfo fileInfo = fileService.uploadVideo(file);
        return Result.success("上传成功", fileInfo);
    }

    @PostMapping("/upload/chunk/init")
    public Result<Map<String, Object>> initChunkUpload(
            @RequestParam("fileName") String fileName,
            @RequestParam("fileSize") Long fileSize,
            @RequestParam(value = "fileType", defaultValue = "video") String fileType) {
        if (!StringUtils.hasText(fileName)) {
            throw new IllegalArgumentException("文件名不能为空");
        }
        if (fileSize == null || fileSize <= 0) {
            throw new IllegalArgumentException("文件大小无效");
        }
        Map<String, Object> result = fileService.initChunkUpload(fileName, fileSize, fileType);
        return Result.success(result);
    }

    @PostMapping("/upload/chunk")
    public Result<String> uploadChunk(
            @RequestParam("fileMd5") String fileMd5,
            @RequestParam("chunkIndex") Integer chunkIndex,
            @RequestParam("file") MultipartFile file) {
        if (!StringUtils.hasText(fileMd5)) {
            throw new IllegalArgumentException("文件标识不能为空");
        }
        if (chunkIndex == null || chunkIndex < 0) {
            throw new IllegalArgumentException("分片索引无效");
        }
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("分片文件不能为空");
        }
        String status = fileService.uploadChunk(fileMd5, chunkIndex, file);
        return Result.success(status);
    }

    @PostMapping("/upload/chunk/merge")
    public Result<FileInfo> mergeChunks(
            @RequestParam("fileMd5") String fileMd5,
            @RequestParam("fileName") String fileName,
            @RequestParam(value = "fileType", defaultValue = "video") String fileType) {
        if (!StringUtils.hasText(fileMd5)) {
            throw new IllegalArgumentException("文件标识不能为空");
        }
        if (!StringUtils.hasText(fileName)) {
            throw new IllegalArgumentException("文件名不能为空");
        }
        FileInfo fileInfo = fileService.mergeChunks(fileMd5, fileName, fileType);
        return Result.success("合并成功", fileInfo);
    }

    @GetMapping("/list")
    public Result<Page<FileInfo>> getFileList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String fileType,
            @RequestParam(required = false) Long userId) {
        int validPageNum = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int validPageSize = (pageSize == null || pageSize < 1 || pageSize > 100) ? 10 : pageSize;
        Page<FileInfo> page = fileService.getFilePage(validPageNum, validPageSize, fileType, userId);
        return Result.success(page);
    }
}
