package com.tonghua.community.module.account.api.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 居民登录结果。
 *
 * @author tonghua
 */
@Data
public class ResidentLoginVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 访问令牌（未注册时为空）
     */
    private String accessToken;

    /**
     * 有效期（秒）
     */
    private Long expireIn;

    /**
     * 是否已完成注册（微信登录未注册时为 false）
     */
    private Boolean registered;

    /**
     * 账号主键
     */
    private Long accountId;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 头像URL
     */
    private String avatarUrl;

    /**
     * 所属社区
     */
    private Long communityId;

    /**
     * 所属社区名称
     */
    private String communityName;

    /**
     * 账号状态
     */
    private String status;

    /**
     * 是否已绑定微信
     */
    private Boolean wechatBound;

    /**
     * 生效中的角色列表：STUDENT/TEACHER/DISTRIBUTOR/OPERATOR/ADMIN
     */
    private List<String> roles;

}
