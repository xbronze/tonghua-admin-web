package com.tonghua.community.module.account.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 关联上课人实体 th_sys_related_person
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_sys_related_person")
public class RelatedPerson extends ThBaseEntity {

    /**
     * 所属账号
     */
    private Long accountId;

    /**
     * 类型：CHILD/ELDER
     */
    private String type;

    /**
     * 姓名
     */
    private String name;

    /**
     * 年龄
     */
    private Integer age;

    /**
     * 删除时间
     */
    private LocalDateTime deletedAt;

}
