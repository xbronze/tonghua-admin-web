package com.tonghua.community.module.catalog.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 场地实体 th_biz_room
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_biz_room")
public class Room extends ThBaseEntity {

    /**
     * 所属社区
     */
    private Long communityId;

    /**
     * 场地名称
     */
    private String name;

    /**
     * 场地容纳人数
     */
    private Integer capacity;

    /**
     * 位置（楼栋/楼层/房间号）
     */
    private String location;

    /**
     * 状态：ENABLED 启用 / DISABLED 停用
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

}
