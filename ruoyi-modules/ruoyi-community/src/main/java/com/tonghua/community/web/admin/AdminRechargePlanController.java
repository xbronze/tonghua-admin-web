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
import com.tonghua.community.module.trade.api.dto.RechargePlanReq;
import com.tonghua.community.module.trade.api.dto.RechargePlanVO;
import com.tonghua.community.module.trade.service.RechargePlanService;

/**
 * 后台充值档位管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/recharge")
public class AdminRechargePlanController extends BaseController {

    private final RechargePlanService service;

    /**
     * 分页查询充值档位。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    @SaCheckPermission("community:recharge:list")
    @GetMapping("/list")
    public R<PageResult<RechargePlanVO>> list(RechargePlanReq req, PageQuery pageQuery) {
        return R.ok(service.page(req, pageQuery));
    }

    /**
     * 查询充值档位详情。
     *
     * @param id 主键
     * @return 详情
     */
    @SaCheckPermission("community:recharge:query")
    @GetMapping("/{id}")
    public R<RechargePlanVO> getInfo(@PathVariable Long id) {
        return R.ok(service.getDetail(id));
    }

    /**
     * 新增充值档位。
     *
     * @param req 请求参数
     * @return 新增主键
     */
    @SaCheckPermission("community:recharge:add")
    @Log(title = "充值档位", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Long> add(@Validated @RequestBody RechargePlanReq req) {
        return R.ok(service.create(req));
    }

    /**
     * 修改充值档位。
     *
     * @param req 请求参数
     * @return 操作结果
     */
    @SaCheckPermission("community:recharge:edit")
    @Log(title = "充值档位", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated @RequestBody RechargePlanReq req) {
        service.update(req);
        return R.ok();
    }

    /**
     * 删除充值档位。
     *
     * @param id 主键
     * @return 操作结果
     */
    @SaCheckPermission("community:recharge:remove")
    @Log(title = "充值档位", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        service.delete(id);
        return R.ok();
    }

}
