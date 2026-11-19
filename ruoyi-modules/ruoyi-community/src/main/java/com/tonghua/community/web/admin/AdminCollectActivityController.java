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
import org.springframework.web.bind.annotation.RestController;
import com.tonghua.community.module.growth.api.dto.CollectActivityReq;
import com.tonghua.community.module.growth.api.dto.CollectActivityVO;
import com.tonghua.community.module.growth.service.CollectActivityService;

/**
 * 后台需求采集活动管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/collect")
public class AdminCollectActivityController extends BaseController {

    private final CollectActivityService service;

    /**
     * 分页查询需求采集活动。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    @SaCheckPermission("community:collect:list")
    @GetMapping("/list")
    public R<PageResult<CollectActivityVO>> list(CollectActivityReq req, PageQuery pageQuery) {
        return R.ok(service.page(req, pageQuery));
    }

    /**
     * 查询需求采集活动详情。
     *
     * @param id 主键
     * @return 详情
     */
    @SaCheckPermission("community:collect:query")
    @GetMapping("/{id}")
    public R<CollectActivityVO> getInfo(@PathVariable Long id) {
        return R.ok(service.getDetail(id));
    }

    /**
     * 新增需求采集活动。
     *
     * @param req 请求参数
     * @return 新增主键
     */
    @SaCheckPermission("community:collect:add")
    @Log(title = "需求采集活动", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Long> add(@Validated @RequestBody CollectActivityReq req) {
        return R.ok(service.create(req));
    }

    /**
     * 修改需求采集活动。
     *
     * @param req 请求参数
     * @return 操作结果
     */
    @SaCheckPermission("community:collect:edit")
    @Log(title = "需求采集活动", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated @RequestBody CollectActivityReq req) {
        service.update(req);
        return R.ok();
    }

    /**
     * 删除需求采集活动。
     *
     * @param id 主键
     * @return 操作结果
     */
    @SaCheckPermission("community:collect:remove")
    @Log(title = "需求采集活动", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        service.delete(id);
        return R.ok();
    }

}
