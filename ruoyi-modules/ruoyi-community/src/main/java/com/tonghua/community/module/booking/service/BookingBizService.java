package com.tonghua.community.module.booking.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.asset.api.dto.AstAccountVO;
import com.tonghua.community.module.booking.api.dto.BookingCreateReq;
import com.tonghua.community.module.booking.api.dto.BookingVO;
import com.tonghua.community.module.booking.api.dto.CheckinReq;
import com.tonghua.community.module.booking.api.dto.MakeupAuditReq;
import com.tonghua.community.module.booking.api.dto.MakeupSubmitReq;

import java.util.List;

/**
 * 预约与核销业务服务。
 *
 * @author tonghua
 */
public interface BookingBizService {

    /**
     * 提交预约。
     *
     * @param req 预约请求
     * @return 预约主键
     */
    Long create(BookingCreateReq req);

    /**
     * 查询账号在指定课程（及课次）下可用的权益卡列表。
     *
     * <p>过滤条件：归属当前账号、状态生效、剩余次数大于 0、未过期、
     * 卡种商品在课程配置的可用卡范围内；月卡还会按课次日期校验每日上限。
     * 公益课返回空列表。</p>
     *
     * @param accountId 账号
     * @param courseId  课程
     * @param sessionId 课次（可选，用于月卡每日上限判断）
     * @return 可用权益卡列表
     */
    List<AstAccountVO> listUsableAssets(Long accountId, Long courseId, Long sessionId);

    /**
     * 取消预约。
     *
     * @param id         预约主键
     * @param accountId  账号（为空表示后台操作）
     * @param cancelType 取消方
     */
    void cancel(Long id, Long accountId, String cancelType);

    /**
     * 后台取消预约。
     *
     * @param id     预约主键
     * @param reason 原因
     */
    void adminCancel(Long id, String reason);

    /**
     * 分页查询我的预约。
     *
     * @param accountId 账号
     * @param status    状态，可为空
     * @param pageQuery 分页参数
     * @return 预约分页结果
     */
    PageResult<BookingVO> pageMy(Long accountId, String status, PageQuery pageQuery);

    /**
     * 查询时段预约名单。
     *
     * @param sessionId 时段
     * @return 预约列表
     */
    List<BookingVO> listSessionBookings(Long sessionId);

    /**
     * 核销预约。
     *
     * @param req 核销请求
     * @return 核销记录主键
     */
    Long checkin(CheckinReq req);

    /**
     * 提交补核销申请。
     *
     * @param req 申请信息
     * @return 申请主键
     */
    Long submitMakeup(MakeupSubmitReq req);

    /**
     * 审核补核销申请。
     *
     * @param req       审核信息
     * @param auditorId 审核人
     */
    void auditMakeup(MakeupAuditReq req, Long auditorId);

    /**
     * 扫描已结束的课次，将未签到的有效预约标记为旷课（NO_SHOW）并结算权益。
     *
     * <p>幂等可重复执行：仅处理状态为 BOOKED 且未签到的预约，结算冻结额度（frozen→used，不退回），
     * 月卡每日额度保持已占用；同时将课次状态置为 FINISHED 避免重复扫描。供定时任务调用。</p>
     *
     * @return 本次标记为旷课的预约数量
     */
    int markNoShowForEndedSessions();

}
