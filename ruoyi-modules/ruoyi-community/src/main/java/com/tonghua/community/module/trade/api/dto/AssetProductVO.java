package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.AssetProduct;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 卡种商品视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = AssetProduct.class)
public class AssetProductVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
