package com.tonghua.community.module.account.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.system.domain.SysOssExt;
import org.dromara.system.domain.vo.SysOssVo;
import org.dromara.system.service.ISysOssService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.tonghua.community.common.enums.ErrorCode;
import com.tonghua.community.common.resident.ResidentLoginHelper;
import com.tonghua.community.common.resident.TeacherLoginHelper;
import com.tonghua.community.module.account.api.dto.AccountSelfRegisterReq;
import com.tonghua.community.module.account.api.dto.ResidentLoginReq;
import com.tonghua.community.module.account.api.dto.ResidentPasswordUpdateReq;
import com.tonghua.community.module.account.api.dto.ResidentProfileUpdateReq;
import com.tonghua.community.module.account.api.dto.ResidentRegisterReq;
import com.tonghua.community.module.account.api.dto.WxLoginReq;
import com.tonghua.community.module.account.api.dto.WxRegisterReq;
import com.tonghua.community.module.account.api.vo.ResidentLoginVO;
import com.tonghua.community.module.account.entity.Account;
import com.tonghua.community.module.account.entity.AccountRole;
import com.tonghua.community.module.account.entity.Community;
import com.tonghua.community.module.account.entity.Teacher;
import com.tonghua.community.module.account.enums.EnableStatus;
import com.tonghua.community.module.account.enums.RoleCode;
import com.tonghua.community.module.account.enums.RoleStatus;
import com.tonghua.community.module.account.mapper.AccountMapper;
import com.tonghua.community.module.account.mapper.AccountRoleMapper;
import com.tonghua.community.module.account.mapper.CommunityMapper;
import com.tonghua.community.module.account.mapper.TeacherMapper;
import com.tonghua.community.module.account.service.AccountService;
import com.tonghua.community.module.account.service.ResidentAuthService;
import com.tonghua.community.module.trade.service.TradeBizService;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 小程序居民端登录服务实现。
 *
 * @author tonghua
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResidentAuthServiceImpl implements ResidentAuthService {

    private static final String STATUS_ENABLED = "ENABLED";
    private static final String WX_CODE2SESSION_URL =
        "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code";

    private final AccountMapper accountMapper;
    private final CommunityMapper communityMapper;
    private final AccountRoleMapper accountRoleMapper;
    private final TeacherMapper teacherMapper;
    private final AccountService accountService;
    private final TradeBizService tradeBizService;
    private final ISysOssService ossService;

    /**
     * 小程序 appid（未配置时微信登录不可用）
     */
    @Value("${wx.miniapp.appid:}")
    private String wxAppid;

    /**
     * 小程序 secret（未配置时微信登录不可用）
     */
    @Value("${wx.miniapp.secret:}")
    private String wxSecret;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResidentLoginVO loginByPassword(ResidentLoginReq req) {
        Account account = accountMapper.selectOne(Wrappers.<Account>lambdaQuery()
            .eq(Account::getPhone, req.getPhone())
            .last("limit 1"));
        if (account != null) {
            // 居民账号存在时以居民账号为准：绑定居民账号的教师登录密码同样以居民账号为准
            if (StringUtils.isBlank(account.getPassword())
                || !BCrypt.checkpw(req.getPassword(), account.getPassword())) {
                throw ErrorCode.LOGIN_FAILED.exception();
            }
            return doLogin(account);
        }
        // 居民账号不存在时，尝试未绑定居民账号的独立教师账号
        Teacher teacher = teacherMapper.selectOne(Wrappers.<Teacher>lambdaQuery()
            .eq(Teacher::getPhone, req.getPhone())
            .eq(Teacher::getStatus, EnableStatus.ENABLED.name())
            .isNotNull(Teacher::getPassword)
            .last("limit 1"));
        if (teacher == null || !BCrypt.checkpw(req.getPassword(), teacher.getPassword())) {
            throw ErrorCode.LOGIN_FAILED.exception();
        }
        return doTeacherLogin(teacher);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResidentLoginVO register(ResidentRegisterReq req) {
        if (!Boolean.TRUE.equals(req.getPrivacyConfirmed())) {
            throw ErrorCode.PARAM_INVALID.exception();
        }
        AccountSelfRegisterReq registerReq = new AccountSelfRegisterReq();
        registerReq.setPhone(req.getPhone());
        registerReq.setPassword(req.getPassword());
        registerReq.setRealName(req.getRealName());
        registerReq.setCommunityId(req.getCommunityId());
        registerReq.setPrivacyConfirmed(Boolean.TRUE);
        accountService.selfRegister(registerReq);
        Account account = accountMapper.selectOne(Wrappers.<Account>lambdaQuery()
            .eq(Account::getPhone, req.getPhone())
            .last("limit 1"));
        if (account == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        handleInvite(account.getId(), req.getInviteCode());
        tradeBizService.issueNewUserCoupons(account.getId());
        return doLogin(account);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResidentLoginVO wxLogin(WxLoginReq req) {
        String openid = code2Session(req.getCode()).openid();
        Account account = findByOpenid(openid);
        if (account == null) {
            // 未注册：返回标记，由前端引导走 wxRegister
            ResidentLoginVO vo = new ResidentLoginVO();
            vo.setRegistered(false);
            return vo;
        }
        return doLogin(account);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResidentLoginVO wxRegister(WxRegisterReq req) {
        if (!Boolean.TRUE.equals(req.getPrivacyConfirmed())) {
            throw ErrorCode.PARAM_INVALID.exception();
        }
        String openid = code2Session(req.getCode()).openid();
        Account existing = findByOpenid(openid);
        if (existing != null) {
            // 幂等：已注册则直接登录
            return doLogin(existing);
        }
        AccountSelfRegisterReq registerReq = new AccountSelfRegisterReq();
        registerReq.setOpenid(openid);
        registerReq.setPhone(req.getPhone());
        registerReq.setPassword(req.getPassword());
        registerReq.setRealName(req.getRealName());
        registerReq.setCommunityId(req.getCommunityId());
        registerReq.setPrivacyConfirmed(Boolean.TRUE);
        accountService.selfRegister(registerReq);
        Account account = findByOpenid(openid);
        if (account == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        handleInvite(account.getId(), req.getInviteCode());
        tradeBizService.issueNewUserCoupons(account.getId());
        return doLogin(account);
    }

    /**
     * 处理邀请关系，并给邀请人发放邀请奖励券。
     *
     * @param accountId  新注册账号
     * @param inviteCode 邀请码（邀请人账号 ID）
     */
    private void handleInvite(Long accountId, String inviteCode) {
        if (StringUtils.isBlank(inviteCode)) {
            return;
        }
        Long inviterId;
        try {
            inviterId = Long.valueOf(inviteCode.trim());
        } catch (NumberFormatException ex) {
            throw ErrorCode.INVITE_CODE_INVALID.exception();
        }
        if (inviterId.equals(accountId)) {
            throw ErrorCode.INVITE_CODE_INVALID.exception();
        }
        Account inviter = accountMapper.selectById(inviterId);
        if (inviter == null || !STATUS_ENABLED.equals(inviter.getStatus())) {
            throw ErrorCode.INVITE_CODE_INVALID.exception();
        }
        Account update = new Account();
        update.setId(accountId);
        update.setInviterId(inviterId);
        accountMapper.updateById(update);
        tradeBizService.issueInviteCoupons(inviterId, accountId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResidentLoginVO bindWechat(WxLoginReq req) {
        if (TeacherLoginHelper.currentTeacherId() != null) {
            throw ErrorCode.TEACHER_WECHAT_BIND_UNSUPPORTED.exception();
        }
        Long accountId = ResidentLoginHelper.requireAccountId();
        WxSession session = code2Session(req.getCode());
        Account other = findByOpenid(session.openid());
        if (other != null && !other.getId().equals(accountId)) {
            throw ErrorCode.OPENID_EXISTS.exception();
        }
        Account update = new Account();
        update.setId(accountId);
        update.setOpenid(session.openid());
        update.setUnionid(session.unionid());
        accountMapper.updateById(update);
        Account account = accountMapper.selectById(accountId);
        if (account == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return buildVo(account);
    }

    @Override
    public ResidentLoginVO current() {
        Long teacherId = TeacherLoginHelper.currentTeacherId();
        if (teacherId != null) {
            Teacher teacher = teacherMapper.selectById(teacherId);
            if (teacher == null) {
                throw ErrorCode.DATA_NOT_FOUND.exception();
            }
            return buildTeacherVo(teacher);
        }
        Long accountId = ResidentLoginHelper.requireAccountId();
        Account account = accountMapper.selectById(accountId);
        if (account == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return buildVo(account);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResidentLoginVO updateProfile(ResidentProfileUpdateReq req) {
        Long teacherId = TeacherLoginHelper.currentTeacherId();
        if (teacherId != null) {
            Teacher update = new Teacher();
            update.setId(teacherId);
            update.setName(req.getRealName().trim());
            teacherMapper.updateById(update);
            Teacher teacher = teacherMapper.selectById(teacherId);
            if (teacher == null) {
                throw ErrorCode.DATA_NOT_FOUND.exception();
            }
            return buildTeacherVo(teacher);
        }
        Long accountId = ResidentLoginHelper.requireAccountId();
        Account update = new Account();
        update.setId(accountId);
        update.setRealName(req.getRealName().trim());
        accountMapper.updateById(update);
        Account account = accountMapper.selectById(accountId);
        if (account == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return buildVo(account);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResidentLoginVO updateAvatar(MultipartFile file) {
        Long accountId = ResidentLoginHelper.requireAccountId();
        if (file == null || file.isEmpty()) {
            throw new ServiceException("头像文件不能为空");
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new ServiceException("头像大小不能超过 5MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new ServiceException("仅支持上传图片文件");
        }
        SysOssExt ossExt = new SysOssExt();
        ossExt.setBizType("user-cover");
        SysOssVo oss = ossService.upload(file, ossExt);
        Long teacherId = TeacherLoginHelper.currentTeacherId();
        if (teacherId != null) {
            Teacher teacherUpdate = new Teacher();
            teacherUpdate.setId(teacherId);
            teacherUpdate.setAvatarUrl(oss.getUrl());
            teacherMapper.updateById(teacherUpdate);
            Teacher teacher = teacherMapper.selectById(teacherId);
            if (teacher == null) {
                throw ErrorCode.DATA_NOT_FOUND.exception();
            }
            return buildTeacherVo(teacher);
        }
        Account update = new Account();
        update.setId(accountId);
        update.setAvatarUrl(oss.getUrl());
        accountMapper.updateById(update);
        Account account = accountMapper.selectById(accountId);
        if (account == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return buildVo(account);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(ResidentPasswordUpdateReq req) {
        Long teacherId = TeacherLoginHelper.currentTeacherId();
        if (teacherId != null) {
            Teacher teacher = teacherMapper.selectById(teacherId);
            if (teacher == null || StringUtils.isBlank(teacher.getPassword())
                || !BCrypt.checkpw(req.getOldPassword(), teacher.getPassword())) {
                throw ErrorCode.PASSWORD_INCORRECT.exception();
            }
            Teacher update = new Teacher();
            update.setId(teacherId);
            update.setPassword(BCrypt.hashpw(req.getNewPassword(), BCrypt.gensalt()));
            teacherMapper.updateById(update);
            return;
        }
        Long accountId = ResidentLoginHelper.requireAccountId();
        Account account = accountMapper.selectById(accountId);
        if (account == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        if (StringUtils.isBlank(account.getPassword())
            || !BCrypt.checkpw(req.getOldPassword(), account.getPassword())) {
            throw ErrorCode.PASSWORD_INCORRECT.exception();
        }
        Account update = new Account();
        update.setId(accountId);
        update.setPassword(BCrypt.hashpw(req.getNewPassword(), BCrypt.gensalt()));
        accountMapper.updateById(update);
    }

    @Override
    public void logout() {
        ResidentLoginHelper.logout();
    }

    /**
     * 校验账号状态、记录登录时间并建立登录态。
     *
     * @param account 账号
     * @return 登录结果
     */
    private ResidentLoginVO doLogin(Account account) {
        if (!STATUS_ENABLED.equals(account.getStatus())) {
            throw ErrorCode.ACCOUNT_DISABLED.exception();
        }
        Account update = new Account();
        update.setId(account.getId());
        update.setLastLoginAt(LocalDateTime.now());
        accountMapper.updateById(update);
        ResidentLoginHelper.login(account.getId(), account.getPhone());
        ResidentLoginVO vo = buildVo(account);
        vo.setAccessToken(StpUtil.getTokenValue());
        vo.setExpireIn(StpUtil.getTokenTimeout());
        return vo;
    }

    /**
     * 校验教师账号状态并建立教师登录态。
     *
     * @param teacher 教师档案
     * @return 登录结果
     */
    private ResidentLoginVO doTeacherLogin(Teacher teacher) {
        if (!EnableStatus.ENABLED.name().equals(teacher.getStatus())) {
            throw ErrorCode.ACCOUNT_DISABLED.exception();
        }
        TeacherLoginHelper.login(teacher.getId(), teacher.getPhone());
        ResidentLoginVO vo = buildTeacherVo(teacher);
        vo.setAccessToken(StpUtil.getTokenValue());
        vo.setExpireIn(StpUtil.getTokenTimeout());
        return vo;
    }

    /**
     * 构造账号信息。
     *
     * @param account 账号
     * @return 账号信息
     */
    private ResidentLoginVO buildVo(Account account) {
        ResidentLoginVO vo = new ResidentLoginVO();
        vo.setRegistered(true);
        vo.setAccountId(account.getId());
        vo.setPhone(account.getPhone());
        vo.setRealName(account.getRealName());
        vo.setAvatarUrl(account.getAvatarUrl());
        vo.setCommunityId(account.getCommunityId());
        vo.setStatus(account.getStatus());
        vo.setWechatBound(StringUtils.isNotBlank(account.getOpenid())
            && !account.getOpenid().startsWith("MANUAL-"));
        vo.setRoles(accountRoleMapper.selectList(Wrappers.<AccountRole>lambdaQuery()
                .eq(AccountRole::getAccountId, account.getId())
                .eq(AccountRole::getStatus, RoleStatus.ACTIVE.name()))
            .stream()
            .map(AccountRole::getRoleCode)
            .distinct()
            .collect(Collectors.toList()));
        if (account.getCommunityId() != null) {
            Community community = communityMapper.selectById(account.getCommunityId());
            if (community != null) {
                vo.setCommunityName(community.getName());
            }
        }
        return vo;
    }

    /**
     * 构造独立教师账号信息（未绑定居民账号的教师）。
     *
     * @param teacher 教师档案
     * @return 账号信息
     */
    private ResidentLoginVO buildTeacherVo(Teacher teacher) {
        ResidentLoginVO vo = new ResidentLoginVO();
        vo.setRegistered(true);
        vo.setAccountId(teacher.getId());
        vo.setPhone(teacher.getPhone());
        vo.setRealName(teacher.getName());
        vo.setAvatarUrl(teacher.getAvatarUrl());
        vo.setCommunityId(teacher.getCommunityId());
        vo.setStatus(teacher.getStatus());
        vo.setWechatBound(false);
        vo.setRoles(List.of(RoleCode.TEACHER.name()));
        if (teacher.getCommunityId() != null) {
            Community community = communityMapper.selectById(teacher.getCommunityId());
            if (community != null) {
                vo.setCommunityName(community.getName());
            }
        }
        return vo;
    }

    /**
     * 按 openid 查询居民账号。
     *
     * @param openid 微信 openid
     * @return 账号，不存在返回 null
     */
    private Account findByOpenid(String openid) {
        return accountMapper.selectOne(Wrappers.<Account>lambdaQuery()
            .eq(Account::getOpenid, openid)
            .last("limit 1"));
    }

    /**
     * 调用微信 jscode2session 用 code 换取微信身份。
     *
     * @param code wx.login 返回的一次性 code
     * @return 微信身份（openid 必填，unionid 可能为空）
     */
    private WxSession code2Session(String code) {
        if (StringUtils.isBlank(wxAppid) || StringUtils.isBlank(wxSecret)) {
            throw ErrorCode.WX_LOGIN_NOT_CONFIGURED.exception();
        }
        String url = String.format(WX_CODE2SESSION_URL, wxAppid, wxSecret,
            URLEncoder.encode(code, StandardCharsets.UTF_8));
        try {
            HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .GET()
                .timeout(Duration.ofSeconds(5))
                .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            JSONObject json = JSONUtil.parseObj(response.body());
            Integer errcode = json.getInt("errcode");
            String openid = json.getStr("openid");
            if ((errcode != null && errcode != 0) || StringUtils.isBlank(openid)) {
                log.warn("微信 jscode2session 返回异常: {}", response.body());
                throw ErrorCode.WX_CODE_INVALID.exception();
            }
            return new WxSession(openid, json.getStr("unionid"));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw ErrorCode.WX_CODE_INVALID.exception();
        } catch (IOException e) {
            log.error("微信 jscode2session 请求失败", e);
            throw ErrorCode.WX_CODE_INVALID.exception();
        }
    }

    /**
     * 微信身份信息。
     *
     * @param openid  微信 openid
     * @param unionid 微信 unionid（可能为空）
     */
    private record WxSession(String openid, String unionid) {
    }

}
