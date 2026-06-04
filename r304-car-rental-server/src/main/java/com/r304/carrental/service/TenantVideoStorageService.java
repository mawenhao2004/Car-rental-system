package com.r304.carrental.service;

import com.r304.carrental.config.UploadProperties;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class TenantVideoStorageService {

    private static final long MAX_BYTES = 80L * 1024 * 1024;
    private static final Set<String> ALLOWED_EXT = Set.of("mp4", "webm", "ogg", "mov");

    private final Path videoDir;

    public TenantVideoStorageService(UploadProperties uploadProperties) {
        this.videoDir = Path.of(uploadProperties.getVideoDir()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(videoDir);
        } catch (IOException e) {
            throw new IllegalStateException("无法创建视频目录: " + videoDir, e);
        }
    }

    public String store(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("请选择视频文件");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new IllegalArgumentException("视频文件不能超过 80MB");
        }
        String ext = extensionOf(file.getOriginalFilename());
        if (!ALLOWED_EXT.contains(ext)) {
            throw new IllegalArgumentException("仅支持 mp4、webm、ogg、mov 格式");
        }
        String contentType = file.getContentType();
        if (contentType != null && !contentType.toLowerCase(Locale.ROOT).startsWith("video/")) {
            throw new IllegalArgumentException("文件类型必须是视频");
        }
        String name = UUID.randomUUID() + "." + ext;
        Path target = videoDir.resolve(name);
        file.transferTo(target.toFile());
        return "/api/uploads/videos/" + name;
    }

    private static String extensionOf(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }
}
