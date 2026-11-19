package com.tonghua.community.module.account.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 老师档案绑定居民账号下拉选项。
 *
 * @author tonghua
 */
@Data
public class TeacherAccountOptionVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 账号主键
     */
    private Long id;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 手机号（完整）
     */
    private String phone;

    /**
     * 所属社区
     */
    private Long communityId;

}
