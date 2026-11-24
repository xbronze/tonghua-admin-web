package com.tonghua.community.web.user;

import cn.dev33.satoken.annotation.SaIgnore;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.tonghua.community.module.catalog.api.dto.ClassTermVO;
import com.tonghua.community.module.catalog.api.dto.CourseReq;
import com.tonghua.community.module.catalog.api.dto.CourseSessionVO;
import com.tonghua.community.module.catalog.api.dto.CourseVO;
import com.tonghua.community.module.catalog.api.dto.RescheduleApplyVO;
import com.tonghua.community.module.catalog.api.dto.RescheduleSubmitReq;
import com.tonghua.community.module.catalog.service.CatalogBizService;
import com.tonghua.community.module.catalog.service.CourseService;

import java.time.LocalDate;
import java.util.List;

/**
 * 小程序课程与排期接口。
 *
 * @author tonghua
 */
@SaIgnore
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/user/catalog")
public class UserCatalogController extends BaseController {

    private final CatalogBizService catalogBizService;
    private final CourseService courseService;

    /**
     * 分页查询已上架课程。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 课程分页结果
     */
    @GetMapping("/course/list")
    public R<PageResult<CourseVO>> courseList(CourseReq req, PageQuery pageQuery) {
        return R.ok(catalogBizService.pageOnlineCourses(req, pageQuery));
    }

    /**
     * 查询课程详情。
     *
     * @param id 课程主键
     * @return 课程详情
     */
    @GetMapping("/course/{id}")
    public R<CourseVO> courseDetail(@PathVariable Long id) {
        return R.ok(courseService.getDetail(id));
    }

    /**
     * 查询可预约时段。
     *
     * @param courseId 课程
     * @param date     日期，可为空
     * @return 时段列表
     */
    @GetMapping("/session/list")
    public R<List<CourseSessionVO>> sessionList(@RequestParam Long courseId,
                                                @RequestParam(required = false) LocalDate date) {
        return R.ok(catalogBizService.listBookableSessions(courseId, date));
    }

    /**
     * 查询报名中的班期。
     *
     * @param communityId 社区，可为空
     * @return 班期列表
     */
    @GetMapping("/term/list")
    public R<List<ClassTermVO>> termList(@RequestParam(required = false) Long communityId) {
        return R.ok(catalogBizService.listEnrollingTerms(communityId));
    }

    /**
     * 查询某课程下的可报名班期。
     *
     * @param id 课程主键
     * @return 班期列表
     */
    @GetMapping("/course/{id}/terms")
    public R<List<ClassTermVO>> courseTerms(@PathVariable Long id) {
        return R.ok(catalogBizService.listTermsByCourseId(id));
    }

    /**
     * 提交调课申请（老师）。
     *
     * @param req 申请信息
     * @return 申请主键
     */
    @PostMapping("/reschedule")
    public R<Long> submitReschedule(@Validated @RequestBody RescheduleSubmitReq req) {
        return R.ok(catalogBizService.submitReschedule(req));
    }

    /**
     * 查询我的调课申请。
     *
     * @param teacherId 老师
     * @return 申请列表
     */
    @GetMapping("/reschedule/my")
    public R<List<RescheduleApplyVO>> myReschedule(@RequestParam Long teacherId) {
        return R.ok(catalogBizService.listRescheduleByTeacher(teacherId));
    }

}
