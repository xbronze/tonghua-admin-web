package com.tonghua.community.module.account.api.dto;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import com.tonghua.community.module.account.entity.RelatedPerson;

import java.io.Serial;
import java.io.Serializable;

/**
 * 关联上课人新增/修改请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = RelatedPerson.class, reverseConvertGenerate = false)
public class RelatedPersonReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    /**
     * 所属账号（待微信登录接入后由登录上下文获取）
     */
    /**
     * 账号（由登录态注入，前端无需传入）
     */
    private Long accountId;

    /**
     * 类型：CHILD/ELDER
     */
    @NotBlank(message = "类型不能为空")
    private String type;

    /**
     * 姓名
     */
    @NotBlank(message = "姓名不能为空")
    @Size(min = 1, max = 10, message = "姓名长度需在 1~10 个字符之间")
    private String name;

    /**
     * 年龄
     */
    @NotNull(message = "年龄不能为空")
    @Min(value = 0, message = "年龄不能小于 0")
    @Max(value = 120, message = "年龄不能大于 120")
    private Integer age;

}
