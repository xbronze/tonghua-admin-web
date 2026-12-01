package com.tonghua.community.common.resident;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.stp.parameter.SaLoginParameter;

/**
 * 小程序教师登录态助手。
 *
 * <p>未绑定居民账号的教师使用独立教师账号登录，loginId 前缀 {@code tch_}，
 * 与居民 token（{@code res_}）及后台管理用户共用 Sa-Token 存储但互不干扰。</p>
 *
 * @author tonghua
 */
public final class TeacherLoginHelper {

    /**
     * 教师 loginId 前缀（Sa-Token 禁止 loginId 中包含冒号，故使用下划线分隔）
     */
    public static final String LOGIN_ID_PREFIX = "tch_";

    /**
     * Token 会话中存放教师主键的键名
     */
    public static final String TEACHER_ID_KEY = "teacherId";

    private TeacherLoginHelper() {
    }

    /**
     * 构造教师 loginId。
     *
     * @param teacherId 教师主键
     * @return loginId
     */
    public static String loginId(Long teacherId) {
        return LOGIN_ID_PREFIX + teacherId;
    }

    /**
     * 建立教师登录态。
     *
     * @param teacherId 教师主键
     * @param phone     手机号（写入 token 扩展信息，便于日志排查）
     */
    public static void login(Long teacherId, String phone) {
        StpUtil.login(loginId(teacherId),
            new SaLoginParameter().setExtra("teacherId", teacherId).setExtra("phone", phone));
        StpUtil.getTokenSession().set(TEACHER_ID_KEY, teacherId);
    }

    /**
     * 获取当前登录的教师主键。
     *
     * @return 教师主键；未登录或非教师 token 返回 null
     */
    public static Long currentTeacherId() {
        if (!StpUtil.isLogin()) {
            return null;
        }
        String loginId = StpUtil.getLoginIdAsString();
        if (loginId == null || !loginId.startsWith(LOGIN_ID_PREFIX)) {
            return null;
        }
        Object value = StpUtil.getTokenSession().get(TEACHER_ID_KEY);
        return value == null ? null : Long.valueOf(value.toString());
    }

    /**
     * 获取当前登录的教师主键，未登录时抛出未登录异常。
     *
     * @return 教师主键
     */
    public static Long requireTeacherId() {
        Long teacherId = currentTeacherId();
        if (teacherId == null) {
            throw NotLoginException.newInstance(StpUtil.getLoginType(), "-100",
                "未登录或登录已失效", StpUtil.getTokenValue());
        }
        return teacherId;
    }

}
