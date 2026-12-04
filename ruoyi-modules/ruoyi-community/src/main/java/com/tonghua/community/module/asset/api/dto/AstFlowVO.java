package com.tonghua.community.module.asset.api.dto;

import com.tonghua.community.module.asset.entity.AstFlow;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 权益流水视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = AstFlow.class)
public class AstFlowVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 权益账户
     */
    private Long assetId;

    /**
     * 权益卡类型（展示用，非持久化）
     */
    private String assetType;

    /**
     * 权益卡名称（展示用，非持久化）
     */
    private String assetProductName;

    /**
     * 账号
     */
    private Long accountId;

    /**
     * 账号姓名（展示用，非持久化）
     */
    private String accountName;

    /**
     * 流水类型
     */
    private String flowType;

    /**
     * 可用次数净变动
     */
    private Integer changeQty;

    /**
     * 变动前
     */
    private Integer beforeQty;

    /**
     * 变动后
     */
    private Integer afterQty;

    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 业务 ID
     */
    private Long bizId;

    /**
     * 关联业务单号（预约单号/订单号，展示用，非持久化）
     */
    private String bizNo;

    /**
     * 反向流水
     */
    private Long reverseOf;

    /**
     * 操作人
     */
    private Long operatorId;

    /**
     * 操作人姓名（展示用，非持久化）；系统自动触发时为「系统」
     */
    private String operatorName;

    /**
     * 原因
     */
    private String reason;

    /**
     * 幂等键
     */
    private String idemKey;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
