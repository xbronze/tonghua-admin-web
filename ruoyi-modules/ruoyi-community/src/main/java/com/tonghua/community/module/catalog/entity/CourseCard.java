package com.tonghua.community.module.catalog.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 课程与卡种商品关联实体 th_course_card。
 *
 * <p>结构化存储课程与卡种商品的绑定关系，取代 {@link Course#getCardTypes()} 的 CSV 字段，
 * 便于按课程校验卡种适用性与按卡种反查适用课程。</p>
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_course_card")
public class CourseCard extends ThBaseEntity {

    /**
     * 课程
     */
    private Long courseId;

    /**
     * 卡种商品
     */
    private Long productId;

}
