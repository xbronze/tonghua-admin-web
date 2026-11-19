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
import com.tonghua.community.module.account.api.dto.TeacherAccountOptionVO;
import com.tonghua.community.module.account.api.dto.TeacherReq;
import com.tonghua.community.module.account.api.dto.TeacherVO;
import com.tonghua.community.module.account.service.TeacherService;

import java.util.List;

/**
 * 后台老师档案管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/teacher")
public class AdminTeacherController extends BaseController {

    private final TeacherService teacherService;

    /**
     * 分页查询老师档案。
     *
     * @param communityId 社区，可为空
     * @param keyword     姓名/手机号关键字，可为空
     * @param status      状态，可为空
     * @param pageQuery   分页参数
     * @return 老师分页结果
     */
    @SaCheckPermission("community:teacher:list")
    @GetMapping("/list")
    public R<PageResult<TeacherVO>> list(@RequestParam(required = false) Long communityId,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) String status,
                                         PageQuery pageQuery) {
        return R.ok(teacherService.page(communityId, keyword, status, pageQuery));
    }

    /**
     * 搜索可绑定的居民账号选项。
     *
     * @param id      账号主键（精确查询，用于编辑回显），可为空
     * @param keyword 姓名/手机号关键字，可为空
     * @return 账号选项列表
     */
    @SaCheckPermission("community:teacher:list")
    @GetMapping("/account-options")
    public R<List<TeacherAccountOptionVO>> accountOptions(@RequestParam(required = false) Long id,
                                                          @RequestParam(required = false) String keyword) {
        return R.ok(teacherService.listAccountOptions(id, keyword));
    }

    /**
     * 查询老师详情。
     *
     * @param id 老师主键
     * @return 老师详情
     */
    @SaCheckPermission("community:teacher:query")
    @GetMapping("/{id}")
    public R<TeacherVO> getInfo(@PathVariable Long id) {
        return R.ok(teacherService.getDetail(id));
    }

    /**
     * 新增老师档案。
     *
     * @param req 老师信息
     * @return 新增主键
     */
    @SaCheckPermission("community:teacher:add")
    @Log(title = "老师档案", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Long> add(@Validated @RequestBody TeacherReq req) {
        return R.ok(teacherService.create(req));
    }

    /**
     * 修改老师档案。
     *
     * @param req 老师信息
     * @return 操作结果
     */
    @SaCheckPermission("community:teacher:edit")
    @Log(title = "老师档案", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> edit(@Validated @RequestBody TeacherReq req) {
        teacherService.update(req);
        return R.ok();
    }

    /**
     * 修改老师状态。
     *
     * @param id     老师主键
     * @param status 目标状态
     * @return 操作结果
     */
    @SaCheckPermission("community:teacher:edit")
    @Log(title = "老师档案", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/status/{status}")
    public R<Void> changeStatus(@PathVariable Long id, @PathVariable String status) {
        teacherService.updateStatus(id, status);
        return R.ok();
    }

    /**
     * 删除老师档案。
     *
     * @param id 老师主键
     * @return 操作结果
     */
    @SaCheckPermission("community:teacher:remove")
    @Log(title = "老师档案", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        teacherService.delete(id);
        return R.ok();
    }

}
