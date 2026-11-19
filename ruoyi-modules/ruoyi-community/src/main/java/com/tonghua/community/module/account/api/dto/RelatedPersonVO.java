package com.tonghua.community.module.account.api.dto;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import com.tonghua.community.module.account.entity.RelatedPerson;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 关联上课人视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = RelatedPerson.class)
public class RelatedPersonVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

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
     * 创建时间
     */
    private LocalDateTime createdAt;

}
