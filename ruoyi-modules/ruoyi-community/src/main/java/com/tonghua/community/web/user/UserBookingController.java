package com.tonghua.community.web.user;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.mybatis.core.page.PageQuery;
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
import com.tonghua.community.common.resident.ResidentLoginHelper;
import com.tonghua.community.module.asset.api.dto.AstAccountVO;
import com.tonghua.community.module.booking.api.dto.BookingCreateReq;
import com.tonghua.community.module.booking.api.dto.BookingVO;
import com.tonghua.community.module.booking.service.BookingBizService;
import com.tonghua.community.module.booking.service.BookingService;

import java.util.List;

/**
 * 小程序预约与核销接口。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/user/booking")
public class UserBookingController extends BaseController {

    private final BookingBizService bookingBizService;
    private final BookingService bookingService;

    /**
     * 提交预约。
     *
     * @param req 预约请求
     * @return 预约主键
     */
    @PostMapping
    public R<Long> create(@Validated @RequestBody BookingCreateReq req) {
        // 强制以登录账号为准，忽略请求体中的 accountId，防止代他人预约
        req.setAccountId(ResidentLoginHelper.requireAccountId());
        return R.ok(bookingBizService.create(req));
    }

    /**
     * 查询当前账号在指定课程（及课次）下可用的权益卡列表。
     *
     * @param courseId  课程
     * @param sessionId 课次（可选，用于月卡每日上限判断）
     * @return 可用权益卡列表
     */
    @GetMapping("/usable-assets")
    public R<List<AstAccountVO>> usableAssets(@RequestParam Long courseId,
                                              @RequestParam(required = false) Long sessionId) {
        Long accountId = ResidentLoginHelper.requireAccountId();
        return R.ok(bookingBizService.listUsableAssets(accountId, courseId, sessionId));
    }

    /**
     * 取消预约。
     *
     * @param id 预约主键
     * @return 操作结果
     */
    @PutMapping("/{id}/cancel")
    public R<Void> cancel(@PathVariable Long id) {
        bookingBizService.cancel(id, ResidentLoginHelper.requireAccountId(), "STUDENT");
        return R.ok();
    }

    /**
     * 查询我的预约。
     *
     * @param status    状态，可为空
     * @param pageQuery 分页参数
     * @return 预约分页结果
     */
    @GetMapping("/my")
    public R<PageResult<BookingVO>> my(@RequestParam(required = false) String status,
                                       PageQuery pageQuery) {
        return R.ok(bookingBizService.pageMy(ResidentLoginHelper.requireAccountId(), status, pageQuery));
    }

    /**
     * 查询预约详情（仅本人）。
     *
     * @param id 预约主键
     * @return 预约详情
     */
    @GetMapping("/{id}")
    public R<BookingVO> detail(@PathVariable Long id) {
        BookingVO vo = bookingService.getDetail(id);
        Long accountId = ResidentLoginHelper.requireAccountId();
        if (vo == null || !accountId.equals(vo.getAccountId())) {
            throw com.tonghua.community.common.enums.ErrorCode.BOOKING_NOT_FOUND.exception();
        }
        return R.ok(vo);
    }

}
