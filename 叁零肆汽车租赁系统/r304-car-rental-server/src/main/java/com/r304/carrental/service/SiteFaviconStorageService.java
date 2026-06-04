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
public class SiteFaviconStorageService {

    private static final long MAX_BYTES = 512 * 1024;
    private static final Set<String> ALLOWED_EXT = Set.of("ico", "png", "jpg", "jpeg", "webp");

    private final Path siteDir;

    public SiteFaviconStorageService(UploadProperties uploadProperties) {
        this.siteDir = Path.of(uploadProperties.getSiteDir()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(siteDir);
        } catch (IOException e) {
            throw new IllegalStateException("无法创建站点资源目录: " + siteDir, e);
        }
    }

    public String store(MultipartFile file) throws IOException {
        return storeWithPrefix(file, "favicon-");
    }

    public String storeBrandLogo(MultipartFile file) throws IOException {
        return storeWithPrefix(file, "brand-logo-");
    }

    private String storeWithPrefix(MultipartFile file, String namePrefix) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("请选择图标文件");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new IllegalArgumentException("网站图标不能超过 512KB");
        }
        String ext = extensionOf(file.getOriginalFilename());
        if (!ALLOWED_EXT.contains(ext)) {
            throw new IllegalArgumentException("仅支持 ico、png、jpg、webp 格式");
        }
        String contentType = file.getContentType();
        if (contentType != null && !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
            throw new IllegalArgumentException("文件类型必须是图片");
        }
        String name = namePrefix + UUID.randomUUID() + "." + ext;
        Path target = siteDir.resolve(name);
        file.transferTo(target.toFile());
        return "/api/uploads/site/" + name;
    }

    private static String extensionOf(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }
}
