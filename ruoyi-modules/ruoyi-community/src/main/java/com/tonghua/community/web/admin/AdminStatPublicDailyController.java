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
import com.tonghua.community.module.growth.api.dto.StatPublicDailyReq;
import com.tonghua.community.module.growth.api.dto.StatPublicDailyVO;
import com.tonghua.community.module.growth.service.StatPublicDailyService;

/**
 * 后台公益服务日报管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/stat-public")
public class AdminStatPublicDailyController extends BaseController {

    private final StatPublicDailyService service;

    /**
     * 分页查询公益服务日报。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    @SaCheckPermission("community:stat-public:list")
    @GetMapping("/list")
    public R<PageResult<StatPublicDailyVO>> list(StatPublicDailyReq req, PageQuery pageQuery) {
        return R.ok(service.page(req, pageQuery));
    }

    /**
     * 查询公益服务日报详情。
     *
     * @param id 主键
     * @return 详情
     */
    @SaCheckPermission("community:stat-public:query")
    @GetMapping("/{id}")
    public R<StatPublicDailyVO> getInfo(@PathVariable Long id) {
        return R.ok(service.getDetail(id));
    }

    /**
     * 新增公益服务日报。
     *
     * @param req 请求参数
     * @return 新增主键
     */
    @SaCheckPermission("community:stat-public:add")
    @Log(title = "公益服务日报", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Long> add(@Validated @RequestBody StatPublicDailyReq req) {
        return R.ok(service.create(req));
    }

    /**
     * 修改公益服务日报。
     *
     * @param req 请求参数
     * @return 操作结果
     */
    @SaCheckPermission("community:stat-public:edit")
    @Log(title = "公益服务日报", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated @RequestBody StatPublicDailyReq req) {
        service.update(req);
        return R.ok();
    }

    /**
     * 删除公益服务日报。
     *
     * @param id 主键
     * @return 操作结果
     */
    @SaCheckPermission("community:stat-public:remove")
    @Log(title = "公益服务日报", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        service.delete(id);
        return R.ok();
    }

}
