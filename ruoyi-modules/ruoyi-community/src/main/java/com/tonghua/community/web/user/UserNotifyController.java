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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.tonghua.community.module.notify.api.dto.MsgMessageReq;
import com.tonghua.community.module.notify.api.dto.MsgMessageVO;
import com.tonghua.community.module.notify.service.MsgMessageService;
import com.tonghua.community.module.notify.service.NotifyBizService;

/**
 * 小程序消息接口。
 *
 * @author tonghua
 */
@SaIgnore
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/user/notify")
public class UserNotifyController extends BaseController {

    private final MsgMessageService msgMessageService;
    private final NotifyBizService notifyBizService;

    /**
     * 我的消息。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 消息分页结果
     */
    @GetMapping("/my")
    public R<PageResult<MsgMessageVO>> my(MsgMessageReq req, PageQuery pageQuery) {
        return R.ok(msgMessageService.page(req, pageQuery));
    }

    /**
     * 标记消息已读。
     *
     * @param id         消息主键
     * @param receiverId 接收账号
     * @return 操作结果
     */
    @PutMapping("/{id}/read")
    public R<Void> read(@PathVariable Long id, @RequestParam Long receiverId) {
        notifyBizService.markRead(id, receiverId);
        return R.ok();
    }

    /**
     * 未读消息数。
     *
     * @param receiverId 接收账号
     * @return 未读数量
     */
    @GetMapping("/unread")
    public R<Long> unread(@RequestParam Long receiverId) {
        return R.ok(notifyBizService.unreadCount(receiverId));
    }

}
