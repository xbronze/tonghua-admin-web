package com.tonghua.community.module.catalog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tonghua.community.module.catalog.entity.CourseCard;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;

/**
 * 课程-卡种商品关联数据层。
 *
 * @author tonghua
 */
public interface CourseCardMapper extends BaseMapper<CourseCard> {

    /**
     * 按课程物理删除关联，重建绑定时使用（避免软删导致唯一键冲突）。
     *
     * @param courseId 课程 ID
     * @return 删除行数
     */
    @Delete("DELETE FROM th_course_card WHERE course_id = #{courseId}")
    int deleteByCourseId(@Param("courseId") Long courseId);

}
