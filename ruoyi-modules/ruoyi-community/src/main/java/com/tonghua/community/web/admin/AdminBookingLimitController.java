package com.tonghua.community.web.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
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
import com.tonghua.community.module.account.api.dto.AppealAuditReq;
import com.tonghua.community.module.account.api.dto.AppealVO;
import com.tonghua.community.module.account.api.dto.BookingLimitReq;
import com.tonghua.community.module.account.api.dto.BookingLimitVO;
import com.tonghua.community.module.account.service.BookingLimitService;

/**
 * 后台限制约课与申诉管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/booking-limit")
public class AdminBookingLimitController extends BaseController {

    private final BookingLimitService bookingLimitService;

    /**
     * 分页查询限制记录。
     *
     * @param accountId 账号，可为空
     * @param status    状态，可为空
     * @param pageQuery 分页参数
     * @return 限制记录分页结果
     */
    @SaCheckPermission("community:limit:list")
    @GetMapping("/list")
    public R<PageResult<BookingLimitVO>> list(@RequestParam(required = false) Long accountId,
                                              @RequestParam(required = false) String status,
                                              PageQuery pageQuery) {
        return R.ok(bookingLimitService.page(accountId, status, pageQuery));
    }

    /**
     * 设置限制约课。
     *
     * @param req 限制信息
     * @return 新增主键
     */
    @SaCheckPermission("community:limit:add")
    @Log(title = "限制约课", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Long> add(@Validated @RequestBody BookingLimitReq req) {
        return R.ok(bookingLimitService.create(req, LoginHelper.getUserId()));
    }

    /**
     * 解除限制约课。
     *
     * @param id 限制记录主键
     * @return 操作结果
     */
    @SaCheckPermission("community:limit:edit")
    @Log(title = "限制约课", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/release")
    public R<Void> release(@PathVariable Long id) {
        bookingLimitService.release(id, LoginHelper.getUserId());
        return R.ok();
    }

    /**
     * 分页查询申诉。
     *
     * @param accountId 账号，可为空
     * @param status    状态，可为空
     * @param pageQuery 分页参数
     * @return 申诉分页结果
     */
    @SaCheckPermission("community:appeal:list")
    @GetMapping("/appeal/list")
    public R<PageResult<AppealVO>> appealList(@RequestParam(required = false) Long accountId,
                                              @RequestParam(required = false) String status,
                                              PageQuery pageQuery) {
        return R.ok(bookingLimitService.pageAppeal(accountId, status, pageQuery));
    }

    /**
     * 审核申诉。
     *
     * @param req 审核信息
     * @return 操作结果
     */
    @SaCheckPermission("community:appeal:audit")
    @Log(title = "限制约课申诉", businessType = BusinessType.UPDATE)
    @PutMapping("/appeal/audit")
    public R<Void> auditAppeal(@Validated @RequestBody AppealAuditReq req) {
        bookingLimitService.auditAppeal(req, LoginHelper.getUserId());
        return R.ok();
    }

}
