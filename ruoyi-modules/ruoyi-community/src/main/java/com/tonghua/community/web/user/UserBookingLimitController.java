package com.tonghua.community.web.user;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.tonghua.community.common.resident.ResidentLoginHelper;
import com.tonghua.community.module.account.api.dto.AppealReq;
import com.tonghua.community.module.account.api.dto.AppealVO;
import com.tonghua.community.module.account.api.dto.BookingLimitVO;
import com.tonghua.community.module.account.service.BookingLimitService;

/**
 * 小程序限制约课与申诉接口。
 *
 * <p>身份取自居民 token。</p>
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/user/booking-limit")
public class UserBookingLimitController extends BaseController {

    private final BookingLimitService bookingLimitService;

    /**
     * 查询当前生效中的限制约课记录。
     *
     * @return 限制记录，无则返回 null
     */
    @GetMapping("/current")
    public R<BookingLimitVO> current() {
        return R.ok(bookingLimitService.currentActive(ResidentLoginHelper.requireAccountId()));
    }

    /**
     * 提交限制约课申诉。
     *
     * @param req 申诉信息
     * @return 申诉主键
     */
    @PostMapping("/appeal")
    public R<Long> submitAppeal(@Validated @RequestBody AppealReq req) {
        req.setAccountId(ResidentLoginHelper.requireAccountId());
        return R.ok(bookingLimitService.submitAppeal(req));
    }

    /**
     * 查询我的申诉记录。
     *
     * @param status    状态，可为空
     * @param pageQuery 分页参数
     * @return 申诉分页结果
     */
    @GetMapping("/appeal/my")
    public R<PageResult<AppealVO>> myAppeal(@RequestParam(required = false) String status,
                                            PageQuery pageQuery) {
        return R.ok(bookingLimitService.pageAppeal(ResidentLoginHelper.requireAccountId(), status, pageQuery));
    }

}
