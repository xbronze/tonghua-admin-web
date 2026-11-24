package com.tonghua.community.module.account.api.dto;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import com.tonghua.community.module.account.entity.Account;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 居民账号视图对象。
 *
 * <p>注意：不包含 password 字段，避免敏感信息泄露。</p>
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = Account.class)
public class AccountVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 头像URL
     */
    private String avatarUrl;

    /**
     * 手机号（脱敏）
     */
    private String phone;

    /**
     * 所属社区
     */
    private Long communityId;

    /**
     * 所属社区名称
     */
    private String communityName;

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
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

}
