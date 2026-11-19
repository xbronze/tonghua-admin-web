package com.tonghua.community.module.catalog.api.dto;

import com.tonghua.community.module.catalog.entity.Room;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 场地视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = Room.class)
public class RoomVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
