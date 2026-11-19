package com.tonghua.community.module.account.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 限制约课申诉实体 th_sys_appeal
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "th_sys_appeal", autoResultMap = true)
public class Appeal extends ThBaseEntity {

    /**
     * 账号
     */
    private Long accountId;

    /**
     * 关联限制记录
     */
    private Long limitId;

    /**
     * 申诉理由
     */
    private String reason;

    /**
     * 图片地址数组（JSON）
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> images;

    /**
     * 状态：PENDING/APPROVED/REJECTED
     */
    private String status;

    /**
     * 审核人
     */
    private Long auditBy;

    /**
     * 审核时间
     */
    private LocalDateTime auditAt;

    /**
     * 审核意见
     */
    private String auditRemark;

}
