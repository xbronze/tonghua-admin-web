package com.tonghua.community.module.booking.service;

import com.tonghua.community.module.booking.api.dto.TeacherCheckinReq;
import com.tonghua.community.module.booking.api.dto.TeacherCheckinResultVO;
import com.tonghua.community.module.booking.api.dto.TeacherHistoryVO;
import com.tonghua.community.module.booking.api.dto.TeacherRosterVO;
import com.tonghua.community.module.booking.api.dto.TeacherScheduleVO;

import java.time.LocalDate;
import java.util.List;

/**
 * 小程序老师端业务服务。
 *
 * @author tonghua
 */
public interface TeacherPortalService {

    /**
     * 查询当前老师指定日期的课表。
     *
     * <p>老师归属规则：班期配置了授课老师则优先，否则继承课程老师。</p>
     *
     * @param date 上课日期
     * @return 课表列表，按开始时刻升序
     */
    List<TeacherScheduleVO> listSchedule(LocalDate date);

    /**
     * 查询当前老师今天及以后所有待上课次。
     *
     * @return 未来课次列表，按上课日期、开始时刻升序
     */
    List<TeacherScheduleVO> listUpcoming();

    /**
     * 查询课次预约名单。
     *
     * @param sessionId 课次主键
     * @return 课次信息与学员名单
     */
    TeacherRosterVO getRoster(Long sessionId);

    /**
     * 按预约手动核销。
     *
     * @param req 核销请求
     * @return 核销结果
     */
    TeacherCheckinResultVO checkinManual(TeacherCheckinReq req);

    /**
     * 按数字核销码核销。
     *
     * @param req 核销请求
     * @return 核销结果
     */
    TeacherCheckinResultVO checkinByCode(TeacherCheckinReq req);

    /**
     * 查询当前老师的历史授课记录（近 50 条）。
     *
     * @return 历史授课列表，按上课日期倒序
     */
    List<TeacherHistoryVO> listHistory();

}
