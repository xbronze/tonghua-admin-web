package com.tonghua.community.config;

import cn.dev33.satoken.stp.StpUtil;
import com.tonghua.community.common.resident.ResidentLoginHelper;
import com.tonghua.community.common.resident.TeacherLoginHelper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 小程序端登录鉴权拦截器。
 *
 * <p>拦截 {@code /api/user/**}，除公开接口外均要求携带有效的小程序登录 token。
 * 居民（{@code res_}）与独立教师账号（{@code tch_}）均为小程序登录身份，一律放行；
 * 居民专属接口在业务层通过 {@link ResidentLoginHelper#requireAccountId()} 再行校验。
 * 其他登录态（如后台管理 token）仍视为未登录拒绝。</p>
 *
 * @author tonghua
 */
public class ResidentAuthInterceptor implements HandlerInterceptor {

    /**
     * 校验小程序登录态。
     *
     * @param request  请求
     * @param response 响应
     * @param handler  处理器
     * @return 是否放行
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (StpUtil.isLogin()) {
            String loginId = StpUtil.getLoginIdAsString();
            if (loginId != null && (loginId.startsWith(ResidentLoginHelper.LOGIN_ID_PREFIX)
                || loginId.startsWith(TeacherLoginHelper.LOGIN_ID_PREFIX))) {
                return true;
            }
        }
        ResidentLoginHelper.requireAccountId();
        return true;
    }

}
