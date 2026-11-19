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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.tonghua.community.module.booking.api.dto.BookingCreateReq;
import com.tonghua.community.module.booking.api.dto.BookingVO;
import com.tonghua.community.module.booking.service.BookingBizService;
import com.tonghua.community.module.booking.service.BookingService;

/**
 * 小程序预约与核销接口。
 *
 * @author tonghua
 */
@SaIgnore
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
        return R.ok(bookingBizService.create(req));
    }

    /**
     * 取消预约。
     *
     * @param id        预约主键
     * @param accountId 账号
     * @return 操作结果
     */
    @PutMapping("/{id}/cancel")
    public R<Void> cancel(@PathVariable Long id, @RequestParam Long accountId) {
        bookingBizService.cancel(id, accountId, "STUDENT");
        return R.ok();
    }

    /**
     * 查询我的预约。
     *
     * @param accountId 账号
     * @param status    状态，可为空
     * @param pageQuery 分页参数
     * @return 预约分页结果
     */
    @GetMapping("/my")
    public R<PageResult<BookingVO>> my(@RequestParam Long accountId,
                                       @RequestParam(required = false) String status,
                                       PageQuery pageQuery) {
        return R.ok(bookingBizService.pageMy(accountId, status, pageQuery));
    }

    /**
     * 查询预约详情。
     *
     * @param id 预约主键
     * @return 预约详情
     */
    @GetMapping("/{id}")
    public R<BookingVO> detail(@PathVariable Long id) {
        return R.ok(bookingService.getDetail(id));
    }

}
