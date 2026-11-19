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
import com.tonghua.community.module.trade.api.dto.CouponTemplateReq;
import com.tonghua.community.module.trade.api.dto.CouponTemplateVO;
import com.tonghua.community.module.trade.service.CouponTemplateService;

/**
 * 后台券模板管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/coupon-template")
public class AdminCouponTemplateController extends BaseController {

    private final CouponTemplateService service;

    /**
     * 分页查询券模板。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    @SaCheckPermission("community:coupon-template:list")
    @GetMapping("/list")
    public R<PageResult<CouponTemplateVO>> list(CouponTemplateReq req, PageQuery pageQuery) {
        return R.ok(service.page(req, pageQuery));
    }

    /**
     * 查询券模板详情。
     *
     * @param id 主键
     * @return 详情
     */
    @SaCheckPermission("community:coupon-template:query")
    @GetMapping("/{id}")
    public R<CouponTemplateVO> getInfo(@PathVariable Long id) {
        return R.ok(service.getDetail(id));
    }

    /**
     * 新增券模板。
     *
     * @param req 请求参数
     * @return 新增主键
     */
    @SaCheckPermission("community:coupon-template:add")
    @Log(title = "券模板", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Long> add(@Validated @RequestBody CouponTemplateReq req) {
        return R.ok(service.create(req));
    }

    /**
     * 修改券模板。
     *
     * @param req 请求参数
     * @return 操作结果
     */
    @SaCheckPermission("community:coupon-template:edit")
    @Log(title = "券模板", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated @RequestBody CouponTemplateReq req) {
        service.update(req);
        return R.ok();
    }

    /**
     * 删除券模板。
     *
     * @param id 主键
     * @return 操作结果
     */
    @SaCheckPermission("community:coupon-template:remove")
    @Log(title = "券模板", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        service.delete(id);
        return R.ok();
    }

}
