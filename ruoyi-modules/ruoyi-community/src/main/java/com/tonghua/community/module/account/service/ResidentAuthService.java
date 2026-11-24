package com.tonghua.community.module.account.service;

import com.tonghua.community.module.account.api.dto.ResidentLoginReq;
import com.tonghua.community.module.account.api.dto.ResidentPasswordUpdateReq;
import com.tonghua.community.module.account.api.dto.ResidentProfileUpdateReq;
import com.tonghua.community.module.account.api.dto.ResidentRegisterReq;
import com.tonghua.community.module.account.api.dto.WxLoginReq;
import com.tonghua.community.module.account.api.dto.WxRegisterReq;
import com.tonghua.community.module.account.api.vo.ResidentLoginVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 小程序居民端登录服务。
 *
 * @author tonghua
 */
public interface ResidentAuthService {

    /**
     * 手机号 + 密码登录。
     *
     * @param req 登录请求
     * @return 登录结果
     */
    ResidentLoginVO loginByPassword(ResidentLoginReq req);

    /**
     * 手机号 + 密码注册并登录（不使用微信身份）。
     *
     * @param req 注册请求
     * @return 登录结果
     */
    ResidentLoginVO register(ResidentRegisterReq req);

    /**
     * 微信小程序登录：用 code 换取 openid 后匹配账号。
     *
     * <p>账号不存在时返回 {@code registered=false}，由前端引导注册。</p>
     *
     * @param req 微信登录请求
     * @return 登录结果
     */
    ResidentLoginVO wxLogin(WxLoginReq req);

    /**
     * 绑定当前登录账号与微信身份（手机号注册的账号补绑微信）。
     *
     * @param req 微信登录请求
     * @return 更新后的账号信息
     */
    ResidentLoginVO bindWechat(WxLoginReq req);

    /**
     * 微信小程序注册并登录。
     *
     * @param req 注册请求
     * @return 登录结果
     */
    ResidentLoginVO wxRegister(WxRegisterReq req);

    /**
     * 查询当前登录居民信息。
     *
     * @return 账号信息（不含令牌）
     */
    ResidentLoginVO current();

    /**
     * 修改当前登录居民的个人信息（所属社区不可修改）。
     *
     * @param req 个人信息
     * @return 更新后的账号信息
     */
    ResidentLoginVO updateProfile(ResidentProfileUpdateReq req);

    /**
     * 修改当前登录居民的头像。
     *
     * @param file 头像文件
     * @return 更新后的账号信息
     */
    ResidentLoginVO updateAvatar(MultipartFile file);

    /**
     * 修改当前登录居民的登录密码。
     *
     * @param req 原密码与新密码
     */
    void changePassword(ResidentPasswordUpdateReq req);

    /**
     * 退出登录。
     */
    void logout();

}
