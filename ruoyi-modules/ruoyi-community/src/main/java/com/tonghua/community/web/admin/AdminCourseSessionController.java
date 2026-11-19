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
import com.tonghua.community.module.catalog.api.dto.CourseSessionReq;
import com.tonghua.community.module.catalog.api.dto.CourseSessionVO;
import com.tonghua.community.module.catalog.service.CourseSessionService;

/**
 * 后台时段/班期课次管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/session")
public class AdminCourseSessionController extends BaseController {

    private final CourseSessionService service;

    /**
     * 分页查询时段/班期课次。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    @SaCheckPermission("community:session:list")
    @GetMapping("/list")
    public R<PageResult<CourseSessionVO>> list(CourseSessionReq req, PageQuery pageQuery) {
        return R.ok(service.page(req, pageQuery));
    }

    /**
     * 查询时段/班期课次详情。
     *
     * @param id 主键
     * @return 详情
     */
    @SaCheckPermission("community:session:query")
    @GetMapping("/{id}")
    public R<CourseSessionVO> getInfo(@PathVariable Long id) {
        return R.ok(service.getDetail(id));
    }

    /**
     * 新增时段/班期课次。
     *
     * @param req 请求参数
     * @return 新增主键
     */
    @SaCheckPermission("community:session:add")
    @Log(title = "时段/班期课次", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Long> add(@Validated @RequestBody CourseSessionReq req) {
        return R.ok(service.create(req));
    }

    /**
     * 修改时段/班期课次。
     *
     * @param req 请求参数
     * @return 操作结果
     */
    @SaCheckPermission("community:session:edit")
    @Log(title = "时段/班期课次", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated @RequestBody CourseSessionReq req) {
        service.update(req);
        return R.ok();
    }

    /**
     * 删除时段/班期课次。
     *
     * @param id 主键
     * @return 操作结果
     */
    @SaCheckPermission("community:session:remove")
    @Log(title = "时段/班期课次", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        service.delete(id);
        return R.ok();
    }

}
