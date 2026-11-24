package com.tonghua.community.module.account.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 居民账号实体 th_sys_account
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_sys_account")
public class Account extends ThBaseEntity {

    /**
     * 微信 openid（保留双轨登录能力）
     */
    private String openid;

    /**
     * 微信 unionid
     */
    private String unionid;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 头像URL
     */
    private String avatarUrl;

    /**
     * 手机号（账号唯一标识）
     */
    private String phone;

    /**
     * 密码（BCrypt 加密）
     */
    private String password;

    /**
     * 所属社区
     */
    private Long communityId;

    /**
     * 邀请人账号 ID
     */
    private Long inviterId;

    /**
     * 状态：ENABLED/DISABLED
     */
    private String status;

    /**
     * 注册时间
     */
    private LocalDateTime registerAt;

    /**
     * 最近登录时间
     */
    private LocalDateTime lastLoginAt;

    /**
     * 隐私政策确认时间
     */
    private LocalDateTime privacyConfirmedAt;

    /**
     * 备注
     */
    private String remark;

}
