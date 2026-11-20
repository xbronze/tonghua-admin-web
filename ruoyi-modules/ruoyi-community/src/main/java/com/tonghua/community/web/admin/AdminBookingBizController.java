package com.tonghua.community.web.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.tonghua.community.module.asset.api.dto.AstAccountVO;
import com.tonghua.community.module.booking.api.dto.BookingVO;
import com.tonghua.community.module.booking.api.dto.CheckinReq;
import com.tonghua.community.module.booking.api.dto.MakeupAuditReq;
import com.tonghua.community.module.booking.api.dto.MakeupSubmitReq;
import com.tonghua.community.module.booking.service.BookingBizService;

import java.util.List;

/**
 * 后台预约与核销扩展管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/booking")
public class AdminBookingBizController extends BaseController {

    private final BookingBizService bookingBizService;

    /**
     * 查询时段预约名单。
     *
     * @param sessionId 时段
     * @return 预约列表
     */
    @SaCheckPermission("community:booking:list")
    @GetMapping("/session/{sessionId}/bookings")
    public R<List<BookingVO>> sessionBookings(@PathVariable Long sessionId) {
        return R.ok(bookingBizService.listSessionBookings(sessionId));
    }

    /**
     * 查询账号在指定课程（及课次）下可用的权益卡列表（代客预约使用）。
     *
     * @param accountId 账号
     * @param courseId  课程
     * @param sessionId 课次（可选，用于月卡每日上限判断）
     * @return 可用权益卡列表
     */
    @SaCheckPermission("community:booking:list")
    @GetMapping("/usable-assets")
    public R<List<AstAccountVO>> usableAssets(@RequestParam Long accountId,
                                              @RequestParam Long courseId,
                                              @RequestParam(required = false) Long sessionId) {
        return R.ok(bookingBizService.listUsableAssets(accountId, courseId, sessionId));
    }

    /**
     * 后台取消预约。
     *
     * @param id     预约主键
     * @param reason 原因
     * @return 操作结果
     */
    @SaCheckPermission("community:booking:edit")
    @Log(title = "取消预约", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/cancel")
    public R<Void> cancel(@PathVariable Long id, @RequestParam(required = false) String reason) {
        bookingBizService.adminCancel(id, reason);
        return R.ok();
    }

    /**
     * 核销预约。
     *
     * @param req 核销请求
     * @return 核销记录主键
     */
    @SaCheckPermission("community:checkin:add")
    @Log(title = "预约核销", businessType = BusinessType.INSERT)
    @PostMapping("/checkin")
    public R<Long> checkin(@Validated @RequestBody CheckinReq req) {
        return R.ok(bookingBizService.checkin(req));
    }

    /**
     * 提交补核销申请。
     *
     * @param req 申请信息
     * @return 申请主键
     */
    @SaCheckPermission("community:makeup:add")
    @Log(title = "补核销申请", businessType = BusinessType.INSERT)
    @PostMapping("/makeup")
    public R<Long> submitMakeup(@Validated @RequestBody MakeupSubmitReq req) {
        return R.ok(bookingBizService.submitMakeup(req));
    }

    /**
     * 审核补核销申请。
     *
     * @param req 审核信息
     * @return 操作结果
     */
    @SaCheckPermission("community:makeup:audit")
    @Log(title = "补核销审核", businessType = BusinessType.UPDATE)
    @PutMapping("/makeup/audit")
    public R<Void> auditMakeup(@Validated @RequestBody MakeupAuditReq req) {
        bookingBizService.auditMakeup(req, LoginHelper.getUserId());
        return R.ok();
    }

}
