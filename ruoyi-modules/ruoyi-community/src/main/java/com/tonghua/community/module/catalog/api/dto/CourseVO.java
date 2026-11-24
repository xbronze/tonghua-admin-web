package com.tonghua.community.module.catalog.api.dto;

import com.tonghua.community.module.catalog.entity.Course;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 课程视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = Course.class)
public class CourseVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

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
     * 适合人群（字典 course_audience，多选逗号分隔；为空表示适合所有人群）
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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
