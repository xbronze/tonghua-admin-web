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
import com.tonghua.community.module.trade.api.dto.AssetProductReq;
import com.tonghua.community.module.trade.api.dto.AssetProductVO;
import com.tonghua.community.module.trade.service.AssetProductService;

/**
 * 后台卡种商品管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/product")
public class AdminAssetProductController extends BaseController {

    private final AssetProductService service;

    /**
     * 分页查询卡种商品。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    @SaCheckPermission("community:product:list")
    @GetMapping("/list")
    public R<PageResult<AssetProductVO>> list(AssetProductReq req, PageQuery pageQuery) {
        return R.ok(service.page(req, pageQuery));
    }

    /**
     * 查询卡种商品详情。
     *
     * @param id 主键
     * @return 详情
     */
    @SaCheckPermission("community:product:query")
    @GetMapping("/{id}")
    public R<AssetProductVO> getInfo(@PathVariable Long id) {
        return R.ok(service.getDetail(id));
    }

    /**
     * 新增卡种商品。
     *
     * @param req 请求参数
     * @return 新增主键
     */
    @SaCheckPermission("community:product:add")
    @Log(title = "卡种商品", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Long> add(@Validated @RequestBody AssetProductReq req) {
        return R.ok(service.create(req));
    }

    /**
     * 修改卡种商品。
     *
     * @param req 请求参数
     * @return 操作结果
     */
    @SaCheckPermission("community:product:edit")
    @Log(title = "卡种商品", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated @RequestBody AssetProductReq req) {
        service.update(req);
        return R.ok();
    }

    /**
     * 删除卡种商品。
     *
     * @param id 主键
     * @return 操作结果
     */
    @SaCheckPermission("community:product:remove")
    @Log(title = "卡种商品", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        service.delete(id);
        return R.ok();
    }

}
