package com.tonghua.community.module.account.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 限制约课申诉提交请求。
 *
 * @author tonghua
 */
@Data
public class AppealReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 账号（待微信登录接入后由登录上下文获取）
     */
    /**
     * 账号（由登录态注入，前端无需传入）
     */
    private Long accountId;

    /**
     * 关联限制记录
     */
    private Long limitId;

    /**
     * 申诉理由
     */
    @NotBlank(message = "申诉理由不能为空")
    @Size(max = 500, message = "申诉理由不能超过 {max} 个字符")
    private String reason;

    /**
     * 图片地址数组
     */
    @Size(max = 9, message = "图片最多上传 9 张")
    private List<String> images;

}
