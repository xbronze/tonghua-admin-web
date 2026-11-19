package com.tonghua.community.module.sysconfig.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 业务参数实体 th_sys_config_param
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_sys_config_param")
public class ConfigParam extends ThBaseEntity {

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

}
