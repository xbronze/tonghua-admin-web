package com.tonghua.community.web.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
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
import com.tonghua.community.module.notify.api.dto.MsgInfoQueryReq;
import com.tonghua.community.module.notify.api.dto.MsgInfoSaveReq;
import com.tonghua.community.module.notify.api.dto.MsgInfoVO;
import com.tonghua.community.module.notify.service.MsgInfoService;

import java.util.List;

/**
 * 后台信息发布管理（公告/消息）。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/msg-info")
public class AdminMsgInfoController extends BaseController {

    private final MsgInfoService service;

    /**
     * 分页查询消息。
     */
    @SaCheckPermission("community:msg:list")
    @GetMapping("/list")
    public R<PageResult<MsgInfoVO>> list(MsgInfoQueryReq req, PageQuery pageQuery) {
        return R.ok(service.adminPage(req, pageQuery));
    }

    /**
     * 查询消息详情。
     */
    @SaCheckPermission("community:msg:query")
    @GetMapping("/{id}")
    public R<MsgInfoVO> getInfo(@PathVariable Long id) {
        return R.ok(service.adminDetail(id));
    }

    /**
     * 新增消息（保存草稿或发布）。
     */
    @SaCheckPermission("community:msg:add")
    @Log(title = "信息发布", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Long> add(@Validated @RequestBody MsgInfoSaveReq req) {
        return R.ok(service.create(req));
    }

    /**
     * 编辑消息（仅草稿/待发布）。
     */
    @SaCheckPermission("community:msg:edit")
    @Log(title = "信息发布", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated @RequestBody MsgInfoSaveReq req) {
        service.update(req);
        return R.ok();
    }

    /**
     * 发布消息。
     */
    @SaCheckPermission("community:msg:edit")
    @Log(title = "发布消息", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/publish")
    public R<Void> publish(@PathVariable Long id) {
        service.publish(id);
        return R.ok();
    }

    /**
     * 撤回消息。
     */
    @SaCheckPermission("community:msg:edit")
    @Log(title = "撤回消息", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/revoke")
    public R<Void> revoke(@PathVariable Long id) {
        service.revoke(id);
        return R.ok();
    }

    /**
     * 设置/取消置顶。
     */
    @SaCheckPermission("community:msg:edit")
    @Log(title = "消息置顶", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/top")
    public R<Void> top(@PathVariable Long id, @RequestParam Integer flag) {
        service.top(id, flag);
        return R.ok();
    }

    /**
     * 设置/取消重要信息。
     */
    @SaCheckPermission("community:msg:edit")
    @Log(title = "重要信息", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/important")
    public R<Void> important(@PathVariable Long id, @RequestParam Integer flag) {
        service.important(id, flag);
        return R.ok();
    }

    /**
     * 删除消息（仅草稿/已撤回）。
     */
    @SaCheckPermission("community:msg:remove")
    @Log(title = "删除消息", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@PathVariable List<Long> ids) {
        service.delete(ids);
        return R.ok();
    }

}
