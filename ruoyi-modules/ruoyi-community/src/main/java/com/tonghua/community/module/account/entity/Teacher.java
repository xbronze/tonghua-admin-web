package com.tonghua.community.module.account.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 老师档案实体 th_sys_teacher
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_sys_teacher")
public class Teacher extends ThBaseEntity {

    /**
     * 关联账号（老师本人微信账号，外聘教师可为空）
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Long accountId;

    /**
     * 姓名
     */
    private String name;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 登录密码（BCrypt 加密；绑定居民账号时以居民账号密码为准）
     */
    private String password;

    /**
     * 头像
     */
    private String avatarUrl;

    /**
     * 简介
     */
    private String intro;

    /**
     * 所属社区
     */
    private Long communityId;

    /**
     * 状态：ENABLED/DISABLED
     */
    private String status;

}
