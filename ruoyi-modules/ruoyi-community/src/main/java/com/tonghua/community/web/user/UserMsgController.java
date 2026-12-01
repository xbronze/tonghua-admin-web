package com.tonghua.community.web.user;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.Collections;
import com.tonghua.community.common.resident.ResidentLoginHelper;
import com.tonghua.community.module.account.entity.Account;
import com.tonghua.community.module.account.mapper.AccountMapper;
import com.tonghua.community.module.notify.api.dto.MsgInfoVO;
import com.tonghua.community.module.notify.service.MsgInfoService;

/**
 * 小程序消息接口（公告/消息）。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/user/msg")
public class UserMsgController extends BaseController {

    private final MsgInfoService msgInfoService;
    private final AccountMapper accountMapper;

    /**
     * 我的消息（可见范围：全部/本社区/指定本人），可按类型筛选。
     *
     * <p>教师等非居民登录态无居民消息，返回空页而非未登录异常，避免前端 401 拦截清空登录态。</p>
     */
    @GetMapping("/my")
    public R<PageResult<MsgInfoVO>> my(@RequestParam(required = false) String msgType, PageQuery pageQuery) {
        Long accountId = ResidentLoginHelper.currentAccountId();
        if (accountId == null) {
            return R.ok(new PageResult<>(Collections.emptyList(), 0));
        }
        return R.ok(msgInfoService.userPage(accountId, currentCommunityId(accountId), msgType, pageQuery));
    }

    /**
     * 未读消息数。非居民登录态返回 0。
     */
    @GetMapping("/unread")
    public R<Long> unread() {
        Long accountId = ResidentLoginHelper.currentAccountId();
        if (accountId == null) {
            return R.ok(0L);
        }
        return R.ok(msgInfoService.unread(accountId, currentCommunityId(accountId)));
    }

    /**
     * 首页跑马灯重要信息。非居民登录态按无社区查询（仅全员范围可见）。
     */
    @GetMapping("/important")
    public R<MsgInfoVO> important() {
        Long accountId = ResidentLoginHelper.currentAccountId();
        if (accountId == null) {
            return R.ok(msgInfoService.importantForUser(null));
        }
        return R.ok(msgInfoService.importantForUser(currentCommunityId(accountId)));
    }

    /**
     * 消息详情（校验可见性并标记已读）。
     */
    @GetMapping("/{id}")
    public R<MsgInfoVO> detail(@PathVariable Long id) {
        Long accountId = ResidentLoginHelper.requireAccountId();
        return R.ok(msgInfoService.userDetail(id, accountId, currentCommunityId(accountId)));
    }

    /**
     * 当前居民所属社区。
     */
    private Long currentCommunityId(Long accountId) {
        Account account = accountMapper.selectById(accountId);
        return account == null ? null : account.getCommunityId();
    }

}
