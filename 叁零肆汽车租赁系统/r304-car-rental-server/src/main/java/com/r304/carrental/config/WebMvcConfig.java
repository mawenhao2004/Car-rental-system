package com.r304.carrental.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.r304.carrental.service.UserAuthService;
import java.nio.file.Path;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final UploadProperties uploadProperties;
    private final StaffAuthInterceptor staffAuthInterceptor;
    private final UserAuthService userAuthService;
    private final ObjectMapper objectMapper;

    public WebMvcConfig(UploadProperties uploadProperties,
                        StaffAuthInterceptor staffAuthInterceptor,
                        UserAuthService userAuthService,
                        ObjectMapper objectMapper) {
        this.uploadProperties = uploadProperties;
        this.staffAuthInterceptor = staffAuthInterceptor;
        this.userAuthService = userAuthService;
        this.objectMapper = objectMapper;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new UserAuthInterceptor(
                        userAuthService,
                        objectMapper,
                        "user",
                        "租客未登录或登录已过期，请重新登录"))
                .addPathPatterns("/api/tenant/**", "/api/auth/real-name")
                .excludePathPatterns(
                        "/api/tenant/vehicles",
                        "/api/tenant/vehicles/stores",
                        "/api/tenant/vehicles/theme-video",
                        "/api/tenant/vehicles/item/**"
                );
        registry.addInterceptor(new UserAuthInterceptor(
                        userAuthService,
                        objectMapper,
                        "admin",
                        "管理员未登录或登录已过期，请重新登录"))
                .addPathPatterns("/api/admin/**");
        registry.addInterceptor(staffAuthInterceptor).addPathPatterns("/api/staff/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path vehicleDir = Path.of(uploadProperties.getVehicleDir()).toAbsolutePath().normalize();
        String vehicleLoc = vehicleDir.toUri().toString();
        if (!vehicleLoc.endsWith("/")) {
            vehicleLoc = vehicleLoc + "/";
        }
        registry.addResourceHandler("/api/uploads/vehicles/**").addResourceLocations(vehicleLoc);

        Path videoDir = Path.of(uploadProperties.getVideoDir()).toAbsolutePath().normalize();
        String videoLoc = videoDir.toUri().toString();
        if (!videoLoc.endsWith("/")) {
            videoLoc = videoLoc + "/";
        }
        registry.addResourceHandler("/api/uploads/videos/**").addResourceLocations(videoLoc);

        Path siteDir = Path.of(uploadProperties.getSiteDir()).toAbsolutePath().normalize();
        String siteLoc = siteDir.toUri().toString();
        if (!siteLoc.endsWith("/")) {
            siteLoc = siteLoc + "/";
        }
        registry.addResourceHandler("/api/uploads/site/**").addResourceLocations(siteLoc);
    }
}
