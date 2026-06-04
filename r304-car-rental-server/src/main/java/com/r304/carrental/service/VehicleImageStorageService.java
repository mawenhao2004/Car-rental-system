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
public class VehicleImageStorageService {

    private static final long MAX_BYTES = 8 * 1024 * 1024;
    private static final Set<String> ALLOWED_EXT = Set.of("jpg", "jpeg", "png", "webp", "gif");

    private final Path vehicleDir;

    public VehicleImageStorageService(UploadProperties uploadProperties) {
        this.vehicleDir = Path.of(uploadProperties.getVehicleDir()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(vehicleDir);
        } catch (IOException e) {
            throw new IllegalStateException("无法创建车辆图片目录: " + vehicleDir, e);
        }
    }

    /**
     * 保存上传文件，返回租户端可用的相对 URL（以 / 开头）。
     */
    public String store(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("请选择图片文件");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new IllegalArgumentException("单张图片不能超过 8MB");
        }
        String original = file.getOriginalFilename();
        String ext = extensionOf(original);
        if (!ALLOWED_EXT.contains(ext)) {
            throw new IllegalArgumentException("仅支持 jpg、png、webp、gif 格式");
        }
        String contentType = file.getContentType();
        if (contentType != null && !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
            throw new IllegalArgumentException("文件类型必须是图片");
        }
        String name = UUID.randomUUID() + "." + ext;
        Path target = vehicleDir.resolve(name);
        file.transferTo(target.toFile());
        return "/api/uploads/vehicles/" + name;
    }

    private static String extensionOf(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }
}
