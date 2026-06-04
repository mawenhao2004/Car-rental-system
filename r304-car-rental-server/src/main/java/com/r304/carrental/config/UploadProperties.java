package com.r304.carrental.config;

import jakarta.annotation.PostConstruct;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "r304.upload")
public class UploadProperties {

    /**
     * 车辆图片存储目录，上传后通过 /api/uploads/vehicles/ 访问。
     */
    private String vehicleDir = "uploads/vehicles";
    /**
     * 客户端背景视频存储目录，上传后通过 /api/uploads/videos/ 访问。
     */
    private String videoDir = "uploads/videos";
    /**
     * 网站 favicon 等站点资源目录，上传后通过 /api/uploads/site/ 访问。
     */
    private String siteDir = "uploads/site";

    @PostConstruct
    void resolveDirsAgainstProjectRoot() {
        Path root = detectProjectRoot();
        vehicleDir = resolveDir(vehicleDir, root, "vehicles");
        videoDir = resolveDir(videoDir, root, "videos");
        siteDir = resolveDir(siteDir, root, "site");
        try {
            Files.createDirectories(Path.of(vehicleDir));
            Files.createDirectories(Path.of(videoDir));
            Files.createDirectories(Path.of(siteDir));
        } catch (Exception ignored) {
            // VehicleImageStorageService 等会在首次上传时再次尝试创建
        }
    }

    private static Path detectProjectRoot() {
        Path cwd = Path.of(System.getProperty("user.dir")).toAbsolutePath().normalize();
        if (Files.exists(cwd.resolve("db").resolve("51a_01.sql"))) {
            return cwd;
        }
        Path parent = cwd.getParent();
        if (parent != null && Files.exists(parent.resolve("db").resolve("51a_01.sql"))) {
            return parent.normalize();
        }
        return cwd;
    }

    private static String resolveDir(String configured, Path projectRoot, String subFolder) {
        if (configured == null || configured.isBlank()) {
            return projectRoot.resolve("uploads").resolve(subFolder).toString();
        }
        Path path = Path.of(configured.trim());
        if (path.isAbsolute()) {
            return path.normalize().toString();
        }
        String normalized = configured.replace('\\', '/');
        if (normalized.startsWith("uploads/")) {
            return projectRoot.resolve(normalized).normalize().toString();
        }
        return projectRoot.resolve("uploads").resolve(subFolder).normalize().toString();
    }

    public String getVehicleDir() {
        return vehicleDir;
    }

    public void setVehicleDir(String vehicleDir) {
        this.vehicleDir = vehicleDir;
    }

    public String getVideoDir() {
        return videoDir;
    }

    public void setVideoDir(String videoDir) {
        this.videoDir = videoDir;
    }

    public String getSiteDir() {
        return siteDir;
    }

    public void setSiteDir(String siteDir) {
        this.siteDir = siteDir;
    }
}
