package com.tonghua.community.module.catalog.api.dto;

import com.tonghua.community.module.catalog.entity.Course;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 课程新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = Course.class, reverseConvertGenerate = false)
public class CourseReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    /**
     * 所属社区
     */
    @NotNull(message = "所属社区不能为空")
    private Long communityId;

    /**
     * 课程名称
     */
    @NotBlank(message = "课程名称不能为空")
    private String name;

    /**
     * 课程分类（字典 course_category）
     */
    @NotBlank(message = "课程分类不能为空")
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
    @NotNull(message = "授课教师不能为空")
    private Long teacherId;

    /**
     * 课程形态（字典 course_form）
     */
    @NotBlank(message = "课程形态不能为空")
    private String form;

    /**
     * 适合人群（字典 course_audience）
     */
    @NotBlank(message = "适合人群不能为空")
    private String audience;

    /**
     * 课程费用（分），公益课为 0
     */
    private Long price;

    /**
     * 人数限制
     */
    @NotNull(message = "人数限制不能为空")
    @Min(value = 1, message = "人数限制必须大于 0")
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
