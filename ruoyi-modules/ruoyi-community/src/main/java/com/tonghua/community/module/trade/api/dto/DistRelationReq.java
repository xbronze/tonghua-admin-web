package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.DistRelation;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 分销关系新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = DistRelation.class, reverseConvertGenerate = false)
public class DistRelationReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    @NotNull(message = "下级买家不能为空")
    /**
     * 下级买家
     */
    private Long buyerId;

    @NotNull(message = "上级分销员不能为空")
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
