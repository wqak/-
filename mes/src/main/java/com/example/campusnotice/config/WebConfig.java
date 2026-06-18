package com.example.campusnotice.config;

import com.example.campusnotice.interceptor.AuthInterceptor;
import com.example.campusnotice.interceptor.UserAuthInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Web配置 - 拦截器 + 静态资源映射
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private AuthInterceptor authInterceptor;

    @Autowired
    private UserAuthInterceptor userAuthInterceptor;

    @Value("${api.prefix}")
    private String apiPrefix;

    @Value("${upload.path}")
    private String uploadPath;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 拦截器1: 需要管理员权限的接口
        registry.addInterceptor(authInterceptor)
                .addPathPatterns(prefixAll("/admin/**",
                        "/notice/add", "/notice/update", "/notice/delete/**", "/notice/top", "/notice/status",
                        "/category/add", "/category/update", "/category/delete/**"));

        // 拦截器2: 需要登录（任何已验证用户）的接口
        registry.addInterceptor(userAuthInterceptor)
                .addPathPatterns(prefixAll(
                        "/user/info", "/user/password", "/user/upgrade", "/user/avatar", "/user/name",
                        "/favorite/add", "/favorite/remove", "/favorite/my", "/favorite/my/details", "/favorite/check",
                        "/upload/**",
                        "/comment/my", "/comment/my/details", "/comment/add", "/comment/delete/**",
                        "/notification/**"));
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射 /uploads/** 到本地文件系统上传目录
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadPath + "/");
    }

    /**
     * 为每个路径添加 api.prefix 前缀
     */
    private String[] prefixAll(String... paths) {
        return Arrays.stream(paths)
                .map(p -> apiPrefix + p)
                .collect(Collectors.toList())
                .toArray(new String[0]);
    }
}
