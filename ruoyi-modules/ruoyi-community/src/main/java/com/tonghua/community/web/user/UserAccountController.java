package com.tonghua.community.web.user;

import cn.dev33.satoken.annotation.SaIgnore;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.tonghua.community.module.account.api.dto.AccountRoleVO;
import com.tonghua.community.module.account.api.dto.AccountSelfRegisterReq;
import com.tonghua.community.module.account.api.dto.AccountVO;
import com.tonghua.community.module.account.api.dto.RelatedPersonReq;
import com.tonghua.community.module.account.api.dto.RelatedPersonVO;
import com.tonghua.community.module.account.service.AccountService;
import com.tonghua.community.module.account.service.RelatedPersonService;

import java.util.List;

/**
 * 小程序账号与关联上课人接口。
 *
 * <p>微信登录尚未接入，暂以路径/参数中的 accountId 标识当前用户。</p>
 *
 * @author tonghua
 */
@SaIgnore
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/user/account")
public class UserAccountController extends BaseController {

    private final AccountService accountService;
    private final RelatedPersonService relatedPersonService;

    /**
     * 居民自助注册（首次绑定社区）。
     *
     * @param req 注册信息
     * @return 新建主键
     */
    @PostMapping("/register")
    public R<Long> register(@Validated @RequestBody AccountSelfRegisterReq req) {
        return R.ok(accountService.selfRegister(req));
    }

    /**
     * 查询我的账号信息。
     *
     * @param accountId 账号
     * @return 账号信息
     */
    @GetMapping("/{accountId}")
    public R<AccountVO> getInfo(@PathVariable Long accountId) {
        return R.ok(accountService.getDetail(accountId));
    }

    /**
     * 查询我的角色。
     *
     * @param accountId 账号
     * @return 角色列表
     */
    @GetMapping("/{accountId}/roles")
    public R<List<AccountRoleVO>> roles(@PathVariable Long accountId) {
        return R.ok(accountService.listRoles(accountId));
    }

    /**
     * 查询我的关联上课人。
     *
     * @param accountId 账号
     * @return 关联上课人列表
     */
    @GetMapping("/{accountId}/related-person")
    public R<List<RelatedPersonVO>> relatedPersonList(@PathVariable Long accountId) {
        return R.ok(relatedPersonService.listByAccount(accountId));
    }

    /**
     * 新增关联上课人。
     *
     * @param req 关联人信息
     * @return 新增主键
     */
    @PostMapping("/related-person")
    public R<Long> addRelatedPerson(@Validated @RequestBody RelatedPersonReq req) {
        return R.ok(relatedPersonService.create(req));
    }

    /**
     * 修改关联上课人。
     *
     * @param req 关联人信息
     * @return 操作结果
     */
    @PutMapping("/related-person")
    public R<Void> editRelatedPerson(@Validated @RequestBody RelatedPersonReq req) {
        relatedPersonService.update(req);
        return R.ok();
    }

    /**
     * 删除关联上课人。
     *
     * @param id        关联人主键
     * @param accountId 账号
     * @return 操作结果
     */
    @DeleteMapping("/related-person/{id}")
    public R<Void> removeRelatedPerson(@PathVariable Long id, @RequestParam Long accountId) {
        relatedPersonService.delete(id, accountId);
        return R.ok();
    }

}
