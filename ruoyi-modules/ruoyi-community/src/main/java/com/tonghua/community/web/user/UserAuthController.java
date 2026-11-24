package com.tonghua.community.web.user;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.tonghua.community.module.account.api.dto.ResidentLoginReq;
import com.tonghua.community.module.account.api.dto.ResidentPasswordUpdateReq;
import com.tonghua.community.module.account.api.dto.ResidentProfileUpdateReq;
import com.tonghua.community.module.account.api.dto.ResidentRegisterReq;
import com.tonghua.community.module.account.api.dto.WxLoginReq;
import com.tonghua.community.module.account.api.dto.WxRegisterReq;
import com.tonghua.community.module.account.api.vo.ResidentLoginVO;
import com.tonghua.community.module.account.service.ResidentAuthService;

/**
 * 小程序居民端登录接口。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/user/auth")
public class UserAuthController extends BaseController {

    private final ResidentAuthService residentAuthService;

    /**
     * 手机号 + 密码登录。
     *
     * @param req 登录请求
     * @return 登录结果
     */
    @PostMapping("/login")
    public R<ResidentLoginVO> login(@Validated @RequestBody ResidentLoginReq req) {
        return R.ok(residentAuthService.loginByPassword(req));
    }

    /**
     * 手机号 + 密码注册并登录。
     *
     * @param req 注册请求
     * @return 登录结果
     */
    @PostMapping("/register")
    public R<ResidentLoginVO> register(@Validated @RequestBody ResidentRegisterReq req) {
        return R.ok(residentAuthService.register(req));
    }

    /**
     * 微信小程序登录（code 换取 openid）。
     *
     * <p>未注册时返回 {@code registered=false}，前端引导完成注册。</p>
     *
     * @param req 微信登录请求
     * @return 登录结果
     */
    @PostMapping("/wx-login")
    public R<ResidentLoginVO> wxLogin(@Validated @RequestBody WxLoginReq req) {
        return R.ok(residentAuthService.wxLogin(req));
    }

    /**
     * 绑定当前账号与微信身份。
     *
     * @param req 微信登录请求
     * @return 更新后的账号信息
     */
    @PostMapping("/bind-wechat")
    public R<ResidentLoginVO> bindWechat(@Validated @RequestBody WxLoginReq req) {
        return R.ok(residentAuthService.bindWechat(req));
    }

    /**
     * 微信小程序注册并登录。
     *
     * @param req 注册请求
     * @return 登录结果
     */
    @PostMapping("/wx-register")
    public R<ResidentLoginVO> wxRegister(@Validated @RequestBody WxRegisterReq req) {
        return R.ok(residentAuthService.wxRegister(req));
    }

    /**
     * 当前登录居民信息。
     *
     * @return 账号信息
     */
    @GetMapping("/me")
    public R<ResidentLoginVO> me() {
        return R.ok(residentAuthService.current());
    }

    /**
     * 修改当前登录居民的个人信息（所属社区不可修改）。
     *
     * @param req 个人信息
     * @return 更新后的账号信息
     */
    @PutMapping("/profile")
    public R<ResidentLoginVO> updateProfile(@Validated @RequestBody ResidentProfileUpdateReq req) {
        return R.ok(residentAuthService.updateProfile(req));
    }

    /**
     * 上传并修改当前登录居民的头像。
     *
     * @param file 头像文件
     * @return 更新后的账号信息
     */
    @PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<ResidentLoginVO> updateAvatar(@RequestPart("file") MultipartFile file) {
        return R.ok(residentAuthService.updateAvatar(file));
    }

    /**
     * 修改当前登录居民的登录密码。
     *
     * @param req 原密码与新密码
     * @return 操作结果
     */
    @PutMapping("/password")
    public R<Void> changePassword(@Validated @RequestBody ResidentPasswordUpdateReq req) {
        residentAuthService.changePassword(req);
        return R.ok();
    }

    /**
     * 退出登录。
     *
     * @return 操作结果
     */
    @PostMapping("/logout")
    public R<Void> logout() {
        residentAuthService.logout();
        return R.ok();
    }

}
