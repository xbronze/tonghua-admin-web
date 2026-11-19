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
import com.tonghua.community.module.catalog.api.dto.CourseReq;
import com.tonghua.community.module.catalog.api.dto.CourseVO;
import com.tonghua.community.module.catalog.service.CourseService;

/**
 * 后台课程管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/course")
public class AdminCourseController extends BaseController {

    private final CourseService service;

    /**
     * 分页查询课程。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    @SaCheckPermission("community:course:list")
    @GetMapping("/list")
    public R<PageResult<CourseVO>> list(CourseReq req, PageQuery pageQuery) {
        return R.ok(service.page(req, pageQuery));
    }

    /**
     * 查询课程详情。
     *
     * @param id 主键
     * @return 详情
     */
    @SaCheckPermission("community:course:query")
    @GetMapping("/{id}")
    public R<CourseVO> getInfo(@PathVariable Long id) {
        return R.ok(service.getDetail(id));
    }

    /**
     * 新增课程。
     *
     * @param req 请求参数
     * @return 新增主键
     */
    @SaCheckPermission("community:course:add")
    @Log(title = "课程", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Long> add(@Validated @RequestBody CourseReq req) {
        return R.ok(service.create(req));
    }

    /**
     * 修改课程。
     *
     * @param req 请求参数
     * @return 操作结果
     */
    @SaCheckPermission("community:course:edit")
    @Log(title = "课程", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated @RequestBody CourseReq req) {
        service.update(req);
        return R.ok();
    }

    /**
     * 删除课程。
     *
     * @param id 主键
     * @return 操作结果
     */
    @SaCheckPermission("community:course:remove")
    @Log(title = "课程", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        service.delete(id);
        return R.ok();
    }

}
