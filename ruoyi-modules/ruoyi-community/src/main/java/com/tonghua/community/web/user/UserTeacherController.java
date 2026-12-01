package com.tonghua.community.web.user;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.tonghua.community.module.booking.api.dto.TeacherCheckinReq;
import com.tonghua.community.module.booking.api.dto.TeacherCheckinResultVO;
import com.tonghua.community.module.booking.api.dto.TeacherHistoryVO;
import com.tonghua.community.module.booking.api.dto.TeacherRosterVO;
import com.tonghua.community.module.booking.api.dto.TeacherScheduleVO;
import com.tonghua.community.module.booking.service.TeacherPortalService;

import java.time.LocalDate;
import java.util.List;

/**
 * 小程序老师端接口：课表 / 名单 / 核销 / 历史授课。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/teacher")
public class UserTeacherController extends BaseController {

    private final TeacherPortalService teacherPortalService;

    /**
     * 查询当前老师指定日期的课表。
     *
     * @param date 上课日期
     * @return 课表列表
     */
    @GetMapping("/schedule/list")
    public R<List<TeacherScheduleVO>> scheduleList(@RequestParam LocalDate date) {
        return R.ok(teacherPortalService.listSchedule(date));
    }

    /**
     * 查询当前老师今天及以后所有待上课次。
     *
     * @return 未来课次列表
     */
    @GetMapping("/schedule/upcoming")
    public R<List<TeacherScheduleVO>> scheduleUpcoming() {
        return R.ok(teacherPortalService.listUpcoming());
    }

    /**
     * 查询课次预约名单。
     *
     * @param sessionId 课次主键
     * @return 课次信息与学员名单
     */
    @GetMapping("/schedule/{sessionId}/roster")
    public R<TeacherRosterVO> roster(@PathVariable Long sessionId) {
        return R.ok(teacherPortalService.getRoster(sessionId));
    }

    /**
     * 按预约手动核销。
     *
     * @param req 核销请求
     * @return 核销结果
     */
    @PostMapping("/checkin/manual")
    public R<TeacherCheckinResultVO> checkinManual(@RequestBody TeacherCheckinReq req) {
        return R.ok(teacherPortalService.checkinManual(req));
    }

    /**
     * 按数字核销码核销。
     *
     * @param req 核销请求
     * @return 核销结果
     */
    @PostMapping("/checkin/code")
    public R<TeacherCheckinResultVO> checkinByCode(@RequestBody TeacherCheckinReq req) {
        return R.ok(teacherPortalService.checkinByCode(req));
    }

    /**
     * 查询当前老师的历史授课记录。
     *
     * @return 历史授课列表
     */
    @GetMapping("/history/list")
    public R<List<TeacherHistoryVO>> historyList() {
        return R.ok(teacherPortalService.listHistory());
    }

}
