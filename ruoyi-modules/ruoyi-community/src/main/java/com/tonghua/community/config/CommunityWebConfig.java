package com.tonghua.community.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 桐花社区模块 Web 配置。
 *
 * <p>注册小程序居民端鉴权拦截器，公开接口放行，其余 {@code /api/user/**} 必须登录。</p>
 *
 * @author tonghua
 */
@Configuration
public class CommunityWebConfig implements WebMvcConfigurer {

    /**
     * 小程序居民端公开接口（无需登录）。
     */
    private static final String[] PUBLIC_USER_PATHS = {
        "/api/user/auth/**",
        "/api/user/account/register",
        "/api/user/community/list",
        "/api/user/catalog/course/list",
        "/api/user/catalog/course/*",
        "/api/user/catalog/session/list",
        "/api/user/catalog/term/list",
        "/api/user/trade/product/list",
        "/api/user/trade/recharge/list",
        "/api/user/trade/groupbuy/list"
    };

    /**
     * 注册居民端鉴权拦截器。
     *
     * @param registry 拦截器注册器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new ResidentAuthInterceptor())
            .addPathPatterns("/api/user/**")
            .excludePathPatterns(PUBLIC_USER_PATHS);
    }

}
