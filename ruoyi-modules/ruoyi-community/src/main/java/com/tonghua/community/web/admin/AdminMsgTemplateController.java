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
import com.tonghua.community.module.notify.api.dto.MsgTemplateReq;
import com.tonghua.community.module.notify.api.dto.MsgTemplateVO;
import com.tonghua.community.module.notify.service.MsgTemplateService;

/**
 * 后台消息模板与开关管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/msg-template")
public class AdminMsgTemplateController extends BaseController {

    private final MsgTemplateService service;

    /**
     * 分页查询消息模板与开关。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    @SaCheckPermission("community:msg-template:list")
    @GetMapping("/list")
    public R<PageResult<MsgTemplateVO>> list(MsgTemplateReq req, PageQuery pageQuery) {
        return R.ok(service.page(req, pageQuery));
    }

    /**
     * 查询消息模板与开关详情。
     *
     * @param id 主键
     * @return 详情
     */
    @SaCheckPermission("community:msg-template:query")
    @GetMapping("/{id}")
    public R<MsgTemplateVO> getInfo(@PathVariable Long id) {
        return R.ok(service.getDetail(id));
    }

    /**
     * 新增消息模板与开关。
     *
     * @param req 请求参数
     * @return 新增主键
     */
    @SaCheckPermission("community:msg-template:add")
    @Log(title = "消息模板与开关", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Long> add(@Validated @RequestBody MsgTemplateReq req) {
        return R.ok(service.create(req));
    }

    /**
     * 修改消息模板与开关。
     *
     * @param req 请求参数
     * @return 操作结果
     */
    @SaCheckPermission("community:msg-template:edit")
    @Log(title = "消息模板与开关", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated @RequestBody MsgTemplateReq req) {
        service.update(req);
        return R.ok();
    }

    /**
     * 删除消息模板与开关。
     *
     * @param id 主键
     * @return 操作结果
     */
    @SaCheckPermission("community:msg-template:remove")
    @Log(title = "消息模板与开关", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        service.delete(id);
        return R.ok();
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
    @PutMapping("/{id}/toggle")
    public R<Void> toggleTemplate(@PathVariable Long id,
                                  @RequestParam Integer enabledFlag) {
        service.toggle(id, enabledFlag);
        return R.ok();
    }

}
