package com.tonghua.community.module.account.api.dto;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import com.tonghua.community.module.account.entity.Teacher;

import java.io.Serial;
import java.io.Serializable;

/**
 * 老师档案新增/修改请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = Teacher.class, reverseConvertGenerate = false)
public class TeacherReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    /**
     * 关联账号（可为空）
     */
    private Long accountId;

    /**
     * 姓名
     */
    @NotBlank(message = "姓名不能为空")
    @Size(max = 32, message = "姓名不能超过 {max} 个字符")
    private String name;

    /**
     * 手机号
     */
    @Size(max = 20, message = "手机号不能超过 {max} 个字符")
    private String phone;

    /**
     * 登录密码（仅未绑定居民账号的教师可独立设置；传入即重置，空表示不修改）
     */
    @Size(max = 64, message = "密码长度不能超过 {max} 个字符")
    private String password;

    /**
     * 头像
     */
    @Size(max = 512, message = "头像地址不能超过 {max} 个字符")
    private String avatarUrl;

    /**
     * 简介
     */
    private String intro;

    /**
     * 所属社区（绑定居民账号时以账号所在社区为准，可为空）
     */
    private Long communityId;

    /**
     * 状态：ENABLED/DISABLED
     */
    private String status;

}
