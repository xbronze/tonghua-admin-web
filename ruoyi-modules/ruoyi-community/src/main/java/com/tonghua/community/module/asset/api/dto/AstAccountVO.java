package com.tonghua.community.module.asset.api.dto;

import com.tonghua.community.module.asset.entity.AstAccount;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 权益账户视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = AstAccount.class)
public class AstAccountVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 持有账号
     */
    private Long accountId;

    /**
     * 持有账号姓名（列表展示用，非持久化）
     */
    private String accountName;

    /**
     * 类型：CARD/MONTHLY/SINGLE
     */
    private String assetType;

    /**
     * 商品定义
     */
    private Long productId;

    /**
     * 名称快照
     */
    private String productName;

    /**
     * 总次数
     */
    private Integer totalQty;

    /**
     * 可用次数
     */
    private Integer remainQty;

    /**
     * 冻结次数
     */
    private Integer frozenQty;

    /**
     * 已核销次数
     */
    private Integer usedQty;

    /**
     * 生效时间
     */
    private LocalDateTime validFrom;

    /**
     * 失效时间
     */
    private LocalDateTime validTo;

    /**
     * 月卡每日上限
     */
    private Integer dailyLimit;

    /**
     * 当日已占次数（仅按课次日期查询可用卡时填充，非持久化字段）
     */
    private Integer todayUsedQty;

    /**
     * 来源订单号
     */
    private String sourceOrderNo;

    /**
     * 状态
     */
    private String status;

    /**
     * 乐观锁版本
     */
    private Integer version;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
