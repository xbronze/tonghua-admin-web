package com.tonghua.community.module.sysconfig.api.dto;

import com.tonghua.community.module.sysconfig.entity.ConfigParam;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 业务参数新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = ConfigParam.class, reverseConvertGenerate = false)
public class ConfigParamReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    @NotBlank(message = "参数键不能为空")
    /**
     * 参数键
     */
    private String paramKey;

    @NotBlank(message = "参数值不能为空")
    /**
     * 参数值
     */
    private String paramValue;

    /**
     * 值类型：INT/STRING/DECIMAL/BOOL/JSON
     */
    private String valueType;

    /**
     * 分组
     */
    private String groupName;

    /**
     * 说明
     */
    private String remark;

    /**
     * 是否允许后台修改
     */
    private Integer editFlag;

}
