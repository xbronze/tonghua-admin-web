package com.tonghua.community.config;

import com.tonghua.community.common.resident.ResidentLoginHelper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 小程序居民端登录鉴权拦截器。
 *
 * <p>拦截 {@code /api/user/**}，除公开接口外均要求携带有效居民 token。</p>
 *
 * @author tonghua
 */
public class ResidentAuthInterceptor implements HandlerInterceptor {

    /**
     * 校验居民登录态。
     *
     * @param request  请求
     * @param response 响应
     * @param handler  处理器
     * @return 是否放行
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        ResidentLoginHelper.requireAccountId();
        return true;
    }

}
