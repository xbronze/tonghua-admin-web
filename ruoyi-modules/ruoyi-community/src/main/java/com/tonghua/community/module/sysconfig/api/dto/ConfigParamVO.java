package com.tonghua.community.module.sysconfig.api.dto;

import com.tonghua.community.module.sysconfig.entity.ConfigParam;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 业务参数视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = ConfigParam.class)
public class ConfigParamVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 参数键
     */
    private String paramKey;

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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
