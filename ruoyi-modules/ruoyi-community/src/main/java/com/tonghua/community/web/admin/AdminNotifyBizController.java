package com.tonghua.community.web.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.tonghua.community.module.notify.api.dto.MsgSendReq;
import com.tonghua.community.module.notify.service.NotifyBizService;

/**
 * 后台消息扩展管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/notify")
public class AdminNotifyBizController extends BaseController {

    private final NotifyBizService notifyBizService;

    /**
     * 发送端内消息。
     *
     * @param req 发送请求
     * @return 消息主键
     */
    @SaCheckPermission("community:msg:add")
    @Log(title = "发送消息", businessType = BusinessType.INSERT)
    @PostMapping("/send")
    public R<Long> send(@Validated @RequestBody MsgSendReq req) {
        return R.ok(notifyBizService.send(req));
    }

    /**
     * 切换消息模板开关。
     *
     * @param id          模板主键
     * @param enabledFlag 开关
     * @return 操作结果
     */
    @SaCheckPermission("community:msg-template:edit")
    @Log(title = "消息模板开关", businessType = BusinessType.UPDATE)
    @PutMapping("/template/{id}/toggle")
    public R<Void> toggleTemplate(@PathVariable Long id,
                                  @RequestParam Integer enabledFlag) {
        notifyBizService.toggleTemplate(id, enabledFlag);
        return R.ok();
    }

}
