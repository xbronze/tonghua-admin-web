package com.tonghua.community.module.catalog.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import com.tonghua.community.module.catalog.api.dto.CourseSessionVO;
import com.tonghua.community.module.catalog.entity.CourseSession;

import java.time.LocalDate;
import java.util.List;

/**
 * 时段/班期课次数据层。
 *
 * @author tonghua
 */
public interface CourseSessionMapper extends BaseMapperPlus<CourseSession, CourseSessionVO> {

    /**
     * 归属条件：班期老师优先，为空继承课程老师，逻辑删除的班期/课程视为未配置。
     */
    String TEACHER_OWNED = """
        LEFT JOIN th_biz_class_term t ON t.id = s.term_id AND t.del_flag = 0
        LEFT JOIN th_biz_course c ON c.id = s.course_id AND c.del_flag = 0
        WHERE s.del_flag = 0 AND s.status != 'CANCELLED'
          AND COALESCE(t.teacher_id, c.teacher_id) = #{teacherId}
        """;

    /**
     * 查询指定教师某日的课次，按开始时刻升序。
     *
     * @param teacherId 老师主键
     * @param date      上课日期
     * @return 课次列表
     */
    @Select("""
        SELECT s.* FROM th_biz_course_session s
        """ + TEACHER_OWNED + """
          AND s.session_date = #{date}
        ORDER BY s.start_time
        """)
    List<CourseSession> selectTeacherSessionsByDate(@Param("teacherId") Long teacherId, @Param("date") LocalDate date);

    /**
     * 查询指定教师的往期课次（已结束或日期早于当天），按日期、时刻倒序取最近 50 条。
     *
     * @param teacherId 老师主键
     * @param today     当前日期
     * @return 课次列表
     */
    @Select("""
        SELECT s.* FROM th_biz_course_session s
        """ + TEACHER_OWNED + """
          AND (s.status = 'FINISHED' OR s.session_date < #{today})
        ORDER BY s.session_date DESC, s.start_time DESC
        LIMIT 50
        """)
    List<CourseSession> selectTeacherHistorySessions(@Param("teacherId") Long teacherId, @Param("today") LocalDate today);

    /**
     * 查询指定教师今天及以后所有待上课次（排除已取消/已结束），按日期、时刻升序。
     *
     * @param teacherId 老师主键
     * @param today     当前日期
     * @return 课次列表
     */
    @Select("""
        SELECT s.* FROM th_biz_course_session s
        """ + TEACHER_OWNED + """
          AND s.session_date >= #{today}
          AND s.status NOT IN ('CANCELLED', 'FINISHED')
        ORDER BY s.session_date, s.start_time
        """)
    List<CourseSession> selectTeacherUpcomingSessions(@Param("teacherId") Long teacherId, @Param("today") LocalDate today);
}
