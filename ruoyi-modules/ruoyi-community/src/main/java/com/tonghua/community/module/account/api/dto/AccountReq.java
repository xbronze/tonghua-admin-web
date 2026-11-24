package com.tonghua.community.module.account.api.dto;

import com.tonghua.community.module.account.entity.Account;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 后台居民账号新增/修改请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = Account.class, reverseConvertGenerate = false)
public class AccountReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    /**
     * 真实姓名
     */
    @Size(max = 32, message = "姓名不能超过 {max} 个字符")
    private String realName;

    /**
     * 头像URL
     */
    @Size(max = 512, message = "头像地址不能超过 {max} 个字符")
    private String avatarUrl;

    /**
     * 手机号（账号唯一标识，修改时校验唯一性）
     */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确")
    private String phone;

    /**
     * 密码（新增时必填，修改时为空则不修改密码）
     */
    @Size(min = 6, max = 32, message = "密码长度应为 6-32 个字符")
    private String password;

    /**
     * 所属社区（必填）
     */
    @NotNull(message = "所属社区不能为空")
    private Long communityId;

    /**
     * 状态：ENABLED/DISABLED（修改时可改，新建默认 ENABLED）
     */
    private String status;

    /**
     * 备注
     */
    @Size(max = 255, message = "备注不能超过 {max} 个字符")
    private String remark;

}
