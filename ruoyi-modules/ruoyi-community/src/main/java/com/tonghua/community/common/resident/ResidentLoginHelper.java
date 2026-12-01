package com.tonghua.community.common.resident;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.stp.parameter.SaLoginParameter;
import com.tonghua.community.common.enums.ErrorCode;

/**
 * 小程序居民登录态助手。
 *
 * <p>居民账号使用独立的 loginId 前缀 {@code res_}，与后台管理用户共用 Sa-Token 存储但互不干扰：
 * 后台 token 无法访问居民端接口，居民 token 也无法进入后台权限体系。</p>
 *
 * @author tonghua
 */
public final class ResidentLoginHelper {

    /**
     * 居民 loginId 前缀（Sa-Token 禁止 loginId 中包含冒号，故使用下划线分隔）
     */
    public static final String LOGIN_ID_PREFIX = "res_";

    /**
     * Token 会话中存放居民账号主键的键名
     */
    public static final String ACCOUNT_ID_KEY = "residentAccountId";

    private ResidentLoginHelper() {
    }

    /**
     * 构造居民 loginId。
     *
     * @param accountId 账号主键
     * @return loginId
     */
    public static String loginId(Long accountId) {
        return LOGIN_ID_PREFIX + accountId;
    }

    /**
     * 建立居民登录态。
     *
     * @param accountId 账号主键
     * @param phone     手机号（写入 token 扩展信息，便于日志排查）
     */
    public static void login(Long accountId, String phone) {
        StpUtil.login(loginId(accountId),
            new SaLoginParameter().setExtra("accountId", accountId).setExtra("phone", phone));
        StpUtil.getTokenSession().set(ACCOUNT_ID_KEY, accountId);
    }

    /**
     * 获取当前登录的居民账号主键。
     *
     * @return 账号主键；未登录或非居民 token 返回 null
     */
    public static Long currentAccountId() {
        if (!StpUtil.isLogin()) {
            return null;
        }
        String loginId = StpUtil.getLoginIdAsString();
        if (loginId == null || !loginId.startsWith(LOGIN_ID_PREFIX)) {
            return null;
        }
        Object value = StpUtil.getTokenSession().get(ACCOUNT_ID_KEY);
        return value == null ? null : Long.valueOf(value.toString());
    }

    /**
     * 获取当前登录的居民账号主键，未登录时抛出未登录异常。
     *
     * <p>教师 token 已登录但非居民身份：抛业务异常（非 401），避免前端 401 拦截清空登录态。</p>
     *
     * @return 账号主键
     */
    public static Long requireAccountId() {
        Long accountId = currentAccountId();
        if (accountId == null) {
            if (isTeacherToken()) {
                throw ErrorCode.TEACHER_ONLY_FEATURE.exception();
            }
            throw NotLoginException.newInstance(StpUtil.getLoginType(), "-100",
                "未登录或登录已失效", StpUtil.getTokenValue());
        }
        return accountId;
    }

    /**
     * 当前请求是否携带教师登录 token。
     *
     * @return 是否为教师 token
     */
    private static boolean isTeacherToken() {
        return StpUtil.isLogin() && StpUtil.getLoginIdAsString().startsWith(TeacherLoginHelper.LOGIN_ID_PREFIX);
    }

    /**
     * 校验并返回账号主键：入参为空时取当前登录账号；入参不为空时必须与当前登录账号一致。
     *
     * @param paramAccountId 请求参数中的账号主键，可为空
     * @return 当前登录账号主键
     */
    public static Long resolveAccountId(Long paramAccountId) {
        Long current = requireAccountId();
        if (paramAccountId != null && !paramAccountId.equals(current)) {
            throw NotLoginException.newInstance(StpUtil.getLoginType(), "-100",
                "无权访问其他账号数据", StpUtil.getTokenValue());
        }
        return current;
    }

    /**
     * 注销当前居民登录态。
     */
    public static void logout() {
        StpUtil.logout();
    }

}
