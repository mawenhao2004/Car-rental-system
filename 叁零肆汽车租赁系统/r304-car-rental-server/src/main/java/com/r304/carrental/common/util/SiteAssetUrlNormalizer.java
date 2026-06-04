package com.r304.carrental.common.util;

public final class SiteAssetUrlNormalizer {

    private static final String SITE_UPLOAD_PREFIX = "/api/uploads/site/";

    private SiteAssetUrlNormalizer() {
    }

    public static String normalize(String raw) {
        if (raw == null) {
            return "";
        }
        String value = raw.trim();
        if (value.isEmpty()) {
            return "";
        }
        if (value.startsWith("http://") || value.startsWith("https://")) {
            return value;
        }
        if (value.startsWith("/api/uploads/site/")) {
            return value;
        }
        if (value.startsWith("/assets/")) {
            return value;
        }
        if (value.startsWith("/api/admin/dashboard/")) {
            String filename = filenameOf(value);
            if (looksLikeSiteAsset(filename)) {
                return SITE_UPLOAD_PREFIX + filename;
            }
        }
        if (value.startsWith("/")) {
            return value;
        }
        String filename = filenameOf(value);
        if (looksLikeSiteAsset(filename)) {
            return SITE_UPLOAD_PREFIX + filename;
        }
        return value.startsWith("/") ? value : "/" + value.replace('\\', '/').replaceAll("^/+", "");
    }

    private static String filenameOf(String value) {
        String normalized = value.replace('\\', '/');
        int idx = normalized.lastIndexOf('/');
        return idx >= 0 ? normalized.substring(idx + 1) : normalized;
    }

    private static boolean looksLikeSiteAsset(String filename) {
        if (filename == null || filename.isBlank()) {
            return false;
        }
        String lower = filename.toLowerCase();
        return lower.endsWith(".png")
                || lower.endsWith(".jpg")
                || lower.endsWith(".jpeg")
                || lower.endsWith(".webp")
                || lower.endsWith(".ico")
                || lower.endsWith(".gif")
                || lower.endsWith(".svg");
    }
}
