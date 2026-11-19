package com.tonghua.community.module.trade.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 分销关系实体 th_biz_dist_relation
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_biz_dist_relation")
public class DistRelation extends ThBaseEntity {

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

}
