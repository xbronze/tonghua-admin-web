package com.tonghua.community.module.asset.api.dto;

import com.tonghua.community.module.asset.entity.AstAccount;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 权益账户新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = AstAccount.class, reverseConvertGenerate = false)
public class AstAccountReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    @NotNull(message = "持有账号不能为空")
    /**
     * 持有账号
     */
    private Long accountId;

    @NotBlank(message = "类型：CARD/MONTHLY/SINGLE不能为空")
    /**
     * 类型：CARD/MONTHLY/SINGLE
     */
    private String assetType;

    /**
     * 商品定义
     */
    private Long productId;

    @NotBlank(message = "名称快照不能为空")
    /**
     * 名称快照
     */
    private String productName;

    @NotNull(message = "总次数不能为空")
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
