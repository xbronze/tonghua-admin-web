package com.tonghua.community.web.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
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
import com.tonghua.community.module.account.api.dto.AccountReq;
import com.tonghua.community.module.account.api.dto.AccountRoleVO;
import com.tonghua.community.module.account.api.dto.AccountStatusReq;
import com.tonghua.community.module.account.api.dto.AccountVO;
import com.tonghua.community.module.account.api.dto.ResetPasswordReq;
import com.tonghua.community.module.account.service.AccountService;

import java.util.List;

/**
 * 后台居民账号管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/account")
public class AdminAccountController extends BaseController {

    private final AccountService accountService;

    /**
     * 分页查询账号。
     *
     * @param communityId 社区，可为空
     * @param keyword     姓名/手机号关键字，可为空
     * @param status      状态，可为空
     * @param pageQuery   分页参数
     * @return 账号分页结果
     */
    @SaCheckPermission("community:account:list")
    @GetMapping("/list")
    public R<PageResult<AccountVO>> list(@RequestParam(required = false) Long communityId,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) String status,
                                         PageQuery pageQuery) {
        return R.ok(accountService.page(communityId, keyword, status, pageQuery));
    }

    /**
     * 居民账号下拉选项（各业务模块选择居民时使用）。
     *
     * @param id      账号主键（精确查询，用于编辑回显），可为空
     * @param keyword 姓名/手机号关键字，可为空
     * @return 账号选项列表
     */
    @SaCheckPermission(value = {
        "community:account:list", "community:limit:list", "community:appeal:list", "community:apply:list",
        "community:booking:list", "community:checkin:list", "community:makeup:list", "community:order:list",
        "community:refund:list", "community:payment:list", "community:coupon:list", "community:coupon-template:list",
        "community:recharge:list", "community:groupbuy-order:list", "community:distributor:list",
        "community:dist-relation:list", "community:commission:list", "community:withdraw:list",
        "community:asset:list", "community:freeze:list", "community:flow:list", "community:monthly-usage:list",
        "community:balance:list", "community:balance-flow:list", "community:collect-submit:list",
        "community:msg:list", "community:msg-log:list", "community:audit-log:list"
    }, mode = SaMode.OR)
    @GetMapping("/options")
    public R<List<AccountVO>> options(@RequestParam(required = false) Long id,
                                      @RequestParam(required = false) String keyword) {
        if (id != null) {
            return R.ok(List.of(accountService.getDetail(id)));
        }
        return R.ok(accountService.page(null, keyword, "ENABLED", new PageQuery(20, 1)).getRows().stream().toList());
    }

    /**
     * 查询账号详情。
     *
     * @param id 账号主键
     * @return 账号详情
     */
    @SaCheckPermission("community:account:query")
    @GetMapping("/{id}")
    public R<AccountVO> getInfo(@PathVariable Long id) {
        return R.ok(accountService.getDetail(id));
    }

    /**
     * 修改账号状态。
     *
     * @param req 状态变更信息
     * @return 操作结果
     */
    @SaCheckPermission("community:account:edit")
    @Log(title = "居民账号", businessType = BusinessType.UPDATE)
    @PutMapping("/status")
    public R<Void> changeStatus(@Validated @RequestBody AccountStatusReq req) {
        accountService.updateStatus(req);
        return R.ok();
    }

    /**
     * 查询账号角色。
     *
     * @param id 账号主键
     * @return 角色列表
     */
    @SaCheckPermission("community:account:query")
    @GetMapping("/{id}/roles")
    public R<List<AccountRoleVO>> roles(@PathVariable Long id) {
        return R.ok(accountService.listRoles(id));
    }

    /**
     * 后台新建居民账号。
     *
     * @param req 账号信息
     * @return 新建主键
     */
    @SaCheckPermission("community:account:add")
    @Log(title = "居民账号", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Long> add(@Validated @RequestBody AccountReq req) {
        return R.ok(accountService.create(req));
    }

    /**
     * 后台修改居民账号信息。
     *
     * @param req 账号信息
     * @return 操作结果
     */
    @SaCheckPermission("community:account:edit")
    @Log(title = "居民账号", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated @RequestBody AccountReq req) {
        accountService.update(req);
        return R.ok();
    }

    /**
     * 管理员重置居民密码。
     *
     * @param id  账号主键
     * @param req 新密码
     * @return 操作结果
     */
    @SaCheckPermission("community:account:edit")
    @Log(title = "居民账号", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/password")
    public R<Void> resetPassword(@PathVariable Long id,
                                 @Validated @RequestBody ResetPasswordReq req) {
        accountService.resetPassword(id, req.getNewPassword());
        return R.ok();
    }

}
