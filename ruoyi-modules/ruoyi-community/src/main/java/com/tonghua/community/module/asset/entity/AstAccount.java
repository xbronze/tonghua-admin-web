package com.tonghua.community.module.asset.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 权益账户实体 th_ast_account
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_ast_account")
public class AstAccount extends ThBaseEntity {

    /**
     * 持有账号
     */
    private Long accountId;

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

}
