package com.tonghua.community.module.account.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 社区（站点）实体 th_sys_community
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_sys_community")
public class Community extends ThBaseEntity {

    /**
     * 社区编号（人工录入，唯一，创建后不可修改）
     */
    private String communityCode;

    /**
     * 社区名称
     */
    private String name;

    /**
     * 地址
     */
    private String address;

    /**
     * 纬度（仅用于就近推荐）
     */
    private BigDecimal latitude;

    /**
     * 经度
     */
    private BigDecimal longitude;

    /**
     * 状态：ENABLED/DISABLED
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

}
