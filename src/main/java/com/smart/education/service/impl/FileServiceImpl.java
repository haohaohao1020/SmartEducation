package com.smart.education.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smart.education.entity.FileInfo;
import com.smart.education.mapper.FileInfoMapper;
import com.smart.education.service.FileService;
import com.smart.education.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
public class FileServiceImpl extends ServiceImpl<FileInfoMapper, FileInfo> implements FileService {

    @Value("${file.upload.path}")
    private String uploadPath;

    @Value("${file.upload.image.path}")
    private String imagePath;

    @Value("${file.upload.image.allowed-types}")
    private String imageAllowedTypes;

    @Value("${file.upload.image.max-size}")
    private Long imageMaxSize;

    @Value("${file.upload.video.path}")
    private String videoPath;

    @Value("${file.upload.video.allowed-types}")
    private String videoAllowedTypes;

    @Value("${file.upload.video.max-size}")
    private Long videoMaxSize;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final long CHUNK_SIZE = 5 * 1024 * 1024;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FileInfo uploadImage(MultipartFile file) {
        validateFile(file, imageAllowedTypes, imageMaxSize);
        return saveFile(file, imagePath, "image");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FileInfo uploadVideo(MultipartFile file) {
        validateFile(file, videoAllowedTypes, videoMaxSize);
        return saveFile(file, videoPath, "video");
    }

    @Override
    public Page<FileInfo> getFilePage(Integer pageNum, Integer pageSize, String fileType, Long userId) {
        Page<FileInfo> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<FileInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FileInfo::getDeleted, 0);

        if (StringUtils.hasText(fileType)) {
            wrapper.eq(FileInfo::getFileType, fileType);
        }
        if (userId != null) {
            wrapper.eq(FileInfo::getUserId, userId);
        }

        wrapper.orderByDesc(FileInfo::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public Map<String, Object> initChunkUpload(String fileName, Long fileSize, String fileType) {
        String fileMd5 = IdUtil.simpleUUID();
        int chunkCount = (int) Math.ceil((double) fileSize / CHUNK_SIZE);

        String chunkKey = "chunk:" + fileMd5;
        Map<String, Object> chunkInfo = new HashMap<>();
        chunkInfo.put("fileName", fileName);
        chunkInfo.put("fileSize", fileSize);
        chunkInfo.put("fileType", fileType);
        chunkInfo.put("chunkCount", chunkCount);
        chunkInfo.put("chunkSize", CHUNK_SIZE);
        chunkInfo.put("uploadedChunks", new HashSet<>());

        redisTemplate.opsForValue().set(chunkKey, chunkInfo, 24, TimeUnit.HOURS);

        Map<String, Object> result = new HashMap<>();
        result.put("fileMd5", fileMd5);
        result.put("chunkCount", chunkCount);
        result.put("chunkSize", CHUNK_SIZE);

        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public String uploadChunk(String fileMd5, Integer chunkIndex, MultipartFile file) {
        String chunkKey = "chunk:" + fileMd5;
        Object obj = redisTemplate.opsForValue().get(chunkKey);
        if (!(obj instanceof Map)) {
            throw new IllegalArgumentException("分片上传未初始化或已过期");
        }
        Map<String, Object> chunkInfo = (Map<String, Object>) obj;

        String chunkDir = uploadPath + "chunks/" + fileMd5 + "/";
        FileUtil.mkdir(chunkDir);

        String chunkPath = chunkDir + chunkIndex;
        try {
            file.transferTo(new File(chunkPath));
        } catch (IOException e) {
            throw new RuntimeException("分片上传失败", e);
        }

        Set<Integer> uploadedChunks;
        Object uploadedObj = chunkInfo.getOrDefault("uploadedChunks", new HashSet<>());
        if (uploadedObj instanceof Set) {
            uploadedChunks = (Set<Integer>) uploadedObj;
        } else {
            uploadedChunks = new HashSet<>();
        }
        uploadedChunks.add(chunkIndex);
        chunkInfo.put("uploadedChunks", uploadedChunks);
        redisTemplate.opsForValue().set(chunkKey, chunkInfo, 24, TimeUnit.HOURS);

        Object countObj = chunkInfo.get("chunkCount");
        int chunkCount = countObj instanceof Integer ? (Integer) countObj : 0;
        if (uploadedChunks.size() == chunkCount) {
            return "ready_to_merge";
        }

        return "chunk_uploaded";
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @SuppressWarnings("unchecked")
    public FileInfo mergeChunks(String fileMd5, String fileName, String fileType) {
        String chunkKey = "chunk:" + fileMd5;
        Object obj = redisTemplate.opsForValue().get(chunkKey);
        if (!(obj instanceof Map)) {
            throw new IllegalArgumentException("分片上传未初始化或已过期");
        }
        Map<String, Object> chunkInfo = (Map<String, Object>) obj;

        String typePath = "video".equals(fileType) ? videoPath : imagePath;
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String relativeDir = typePath + datePath + "/";
        String fullDir = uploadPath + relativeDir;
        FileUtil.mkdir(fullDir);

        String extension = FileUtil.extName(fileName);
        String newFileName = IdUtil.simpleUUID() + "." + extension;
        String relativePath = relativeDir + newFileName;
        String fullPath = uploadPath + relativePath;

        Object countObj = chunkInfo.get("chunkCount");
        int chunkCount = countObj instanceof Integer ? (Integer) countObj : 0;
        String chunkDir = uploadPath + "chunks/" + fileMd5 + "/";

        try (RandomAccessFile raf = new RandomAccessFile(fullPath, "rw")) {
            for (int i = 0; i < chunkCount; i++) {
                String chunkPath = chunkDir + i;
                Path path = Paths.get(chunkPath);
                byte[] bytes = Files.readAllBytes(path);
                raf.write(bytes);
            }
        } catch (IOException e) {
            throw new RuntimeException("文件合并失败", e);
        }

        FileUtil.del(chunkDir);
        redisTemplate.delete(chunkKey);

        Long userId = UserContext.getUserId();
        File mergedFile = new File(fullPath);
        long fileSize = mergedFile.length();

        FileInfo fileInfo = new FileInfo();
        fileInfo.setUserId(userId);
        fileInfo.setOriginalName(fileName);
        fileInfo.setFileName(newFileName);
        fileInfo.setFileType(fileType);
        fileInfo.setFileSize(fileSize);
        fileInfo.setFileUrl("/upload/" + relativePath);
        fileInfo.setStoragePath(fullPath);
        fileInfo.setStatus(1);

        this.save(fileInfo);

        return fileInfo;
    }

    private void validateFile(MultipartFile file, String allowedTypes, Long maxSize) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        String extension = FileUtil.extName(originalFilename).toLowerCase();
        List<String> allowedTypeList = Arrays.asList(allowedTypes.split(","));
        if (!allowedTypeList.contains(extension)) {
            throw new IllegalArgumentException("不支持的文件类型，支持的类型：" + allowedTypes);
        }

        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException("文件大小超过限制，最大允许：" + (maxSize / 1024 / 1024) + "MB");
        }
    }

    private FileInfo saveFile(MultipartFile file, String typePath, String fileType) {
        Long userId = UserContext.getUserId();
        String originalFilename = file.getOriginalFilename();
        String extension = FileUtil.extName(originalFilename);

        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String relativeDir = typePath + datePath + "/";
        String fullDir = uploadPath + relativeDir;
        FileUtil.mkdir(fullDir);

        String newFileName = IdUtil.simpleUUID() + "." + extension;
        String relativePath = relativeDir + newFileName;
        String fullPath = uploadPath + relativePath;

        try {
            file.transferTo(new File(fullPath));
        } catch (IOException e) {
            throw new RuntimeException("文件保存失败", e);
        }

        FileInfo fileInfo = new FileInfo();
        fileInfo.setUserId(userId);
        fileInfo.setOriginalName(originalFilename);
        fileInfo.setFileName(newFileName);
        fileInfo.setFileType(fileType);
        fileInfo.setFileSize(file.getSize());
        fileInfo.setFileUrl("/upload/" + relativePath);
        fileInfo.setStoragePath(fullPath);
        fileInfo.setStatus(1);

        this.save(fileInfo);

        return fileInfo;
    }
}
