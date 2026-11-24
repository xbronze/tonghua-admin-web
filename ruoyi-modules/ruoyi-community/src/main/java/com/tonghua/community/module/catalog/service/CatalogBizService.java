package com.tonghua.community.module.catalog.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.catalog.api.dto.ClassTermVO;
import com.tonghua.community.module.catalog.api.dto.CourseReq;
import com.tonghua.community.module.catalog.api.dto.CourseSessionVO;
import com.tonghua.community.module.catalog.api.dto.CourseVO;
import com.tonghua.community.module.catalog.api.dto.RescheduleApplyVO;
import com.tonghua.community.module.catalog.api.dto.RescheduleAuditReq;
import com.tonghua.community.module.catalog.api.dto.RescheduleSubmitReq;
import com.tonghua.community.module.catalog.api.dto.SessionGenerateReq;

import java.time.LocalDate;
import java.util.List;

/**
 * 课程与排期业务服务。
 *
 * @author tonghua
 */
public interface CatalogBizService {

    /**
     * 修改课程状态。
     *
     * @param id     课程主键
     * @param status 目标状态
     */
    void updateCourseStatus(Long id, String status);

    /**
     * 批量生成课程时段。
     *
     * @param req 排课参数
     * @return 生成条数
     */
    int generateSessions(SessionGenerateReq req);

    /**
     * 取消时段。
     *
     * @param id     时段主键
     * @param reason 取消原因
     */
    void cancelSession(Long id, String reason);

    /**
     * 取消班期。
     *
     * @param id     班期主键
     * @param reason 取消原因
     */
    void cancelTerm(Long id, String reason);

    /**
     * 提交调课申请。
     *
     * @param req 申请信息
     * @return 申请主键
     */
    Long submitReschedule(RescheduleSubmitReq req);

    /**
     * 审核调课申请。
     *
     * @param req       审核信息
     * @param auditorId 审核人
     */
    void auditReschedule(RescheduleAuditReq req, Long auditorId);

    /**
     * 查询老师调课申请。
     *
     * @param teacherId 老师
     * @return 申请列表
     */
    List<RescheduleApplyVO> listRescheduleByTeacher(Long teacherId);

    /**
     * 小程序分页查询已上架课程。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 课程分页结果
     */
    PageResult<CourseVO> pageOnlineCourses(CourseReq req, PageQuery pageQuery);

    /**
     * 查询可预约时段。
     *
     * @param courseId 课程
     * @param date     日期，可为空
     * @return 时段列表
     */
    List<CourseSessionVO> listBookableSessions(Long courseId, LocalDate date);

    /**
     * 查询报名中的班期。
     *
     * @param communityId 社区，可为空
     * @return 班期列表
     */
    List<ClassTermVO> listEnrollingTerms(Long communityId);

    /**
     * 查询某课程下的可报名班期（状态为 ENROLLING 且未过报名截止）。
     *
     * @param courseId 课程主键
     * @return 班期列表，按开班日期升序
     */
    List<ClassTermVO> listTermsByCourseId(Long courseId);

}
