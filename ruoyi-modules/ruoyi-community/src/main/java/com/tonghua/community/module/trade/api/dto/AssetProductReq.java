package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.AssetProduct;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 卡种商品新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = AssetProduct.class, reverseConvertGenerate = false)
public class AssetProductReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    /**
     * 适用社区
     */
    private Long communityId;

    @NotBlank(message = "商品名称不能为空")
    /**
     * 商品名称
     */
    private String name;

    @NotBlank(message = "类型：CARD/MONTHLY/SINGLE不能为空")
    /**
     * 类型：CARD/MONTHLY/SINGLE
     */
    private String assetType;

    /**
     * 适用课程范围
     */
    private String courseScope;

    @NotNull(message = "总次数不能为空")
    /**
     * 总次数
     */
    private Integer totalQty;

    @NotNull(message = "有效天数不能为空")
    /**
     * 有效天数
     */
    private Integer validDays;

    /**
     * 月卡每日可约节数
     */
    private Integer dailyLimit;

    @NotNull(message = "售价（分）不能为空")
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
