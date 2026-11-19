package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.DistRelation;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 分销关系视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = DistRelation.class)
public class DistRelationVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 下级买家
     */
    private Long buyerId;

    /**
     * 上级分销员
     */
    private Long distributorId;

    /**
     * 首次有效订单号
     */
    private String bindOrderNo;

    /**
     * 绑定时间
     */
    private LocalDateTime bindAt;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
