package com.tonghua.community.module.asset.api.dto;

import com.tonghua.community.module.asset.entity.AstBalanceFlow;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 余额流水视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = AstBalanceFlow.class)
public class AstBalanceFlowVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 账号
     */
    private Long accountId;

    /**
     * 账号姓名（列表展示用，非持久化）
     */
    private String accountName;

    /**
     * 流水类型
     */
    private String flowType;

    /**
     * 变动金额（分）
     */
    private Long changeAmount;

    /**
     * 变动前
     */
    private Long beforeAmount;

    /**
     * 变动后
     */
    private Long afterAmount;

    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 业务 ID
     */
    private Long bizId;

    /**
     * 关联业务单号（展示用，非持久化）
     */
    private String bizNo;

    /**
     * 备注
     */
    private String remark;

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
