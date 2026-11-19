package com.tonghua.community.module.account.api.dto;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import com.tonghua.community.module.account.entity.Teacher;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 老师档案视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = Teacher.class)
public class TeacherVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 关联账号
     */
    private Long accountId;

    /**
     * 关联账号昵称
     */
    private String accountNickname;

    /**
     * 姓名
     */
    private String name;

    /**
     * 手机号（脱敏）
     */
    private String phone;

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
     * 所属社区名称
     */
    private String communityName;

    /**
     * 状态：ENABLED/DISABLED
     */
    private String status;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

}
