package com.tonghua.community.module.trade.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 卡种商品实体 th_biz_asset_product
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_biz_asset_product")
public class AssetProduct extends ThBaseEntity {

    /**
     * 适用社区
     */
    private Long communityId;

    /**
     * 商品名称
     */
    private String name;

    /**
     * 类型：CARD/MONTHLY/SINGLE
     */
    private String assetType;

    /**
     * 适用课程范围
     */
    private String courseScope;

    /**
     * 总次数
     */
    private Integer totalQty;

    /**
     * 有效天数
     */
    private Integer validDays;

    /**
     * 月卡每日可约节数
     */
    private Integer dailyLimit;

    /**
     * 售价（分）
     */
    private Long price;

    /**
     * 状态：ON_SALE/OFF_SALE
     */
    private String status;

    /**
     * 排序
     */
    private Integer sortNo;

    /**
     * 购买须知
     */
    private String remark;

}
