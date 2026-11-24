package com.tonghua.community.module.catalog.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 课程实体 th_biz_course
 *
 * <p>课程为商品模板，开课周期由班期（th_biz_class_term）管理。</p>
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_biz_course")
public class Course extends ThBaseEntity {

    /**
     * 所属社区
     */
    private Long communityId;

    /**
     * 课程名称
     */
    private String name;

    /**
     * 课程分类（字典 course_category）
     */
    private String category;

    /**
     * 封面
     */
    private String coverUrl;

    /**
     * 课程详情
     */
    private String detail;

    /**
     * 授课教师
     */
    private Long teacherId;

    /**
     * 课程形态（字典 course_form）
     */
    private String form;

    /**
     * 适合人群（字典 course_audience，多选逗号分隔，如 CHILD,ADULT；为空表示适合所有人群）
     */
    private String audience;

    /**
     * 课程费用（分），公益课为 0
     */
    private Long price;

    /**
     * 人数限制
     */
    private Integer capacity;

    /**
     * 适用卡类型（卡种商品 ID，逗号分隔）
     */
    private String cardTypes;

    /**
     * 是否公益课
     */
    private Integer publicFlag;

    /**
     * 状态：DRAFT 草稿 / PUBLISHED 已发布 / OFFLINE 已下架
     */
    private String status;

}
