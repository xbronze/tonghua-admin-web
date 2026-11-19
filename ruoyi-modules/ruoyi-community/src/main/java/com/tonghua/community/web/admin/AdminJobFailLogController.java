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
import com.tonghua.community.module.sysconfig.api.dto.JobFailLogReq;
import com.tonghua.community.module.sysconfig.api.dto.JobFailLogVO;
import com.tonghua.community.module.sysconfig.service.JobFailLogService;

/**
 * 后台任务失败明细管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/job-log")
public class AdminJobFailLogController extends BaseController {

    private final JobFailLogService service;

    /**
     * 分页查询任务失败明细。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    @SaCheckPermission("community:job-log:list")
    @GetMapping("/list")
    public R<PageResult<JobFailLogVO>> list(JobFailLogReq req, PageQuery pageQuery) {
        return R.ok(service.page(req, pageQuery));
    }

    /**
     * 查询任务失败明细详情。
     *
     * @param id 主键
     * @return 详情
     */
    @SaCheckPermission("community:job-log:query")
    @GetMapping("/{id}")
    public R<JobFailLogVO> getInfo(@PathVariable Long id) {
        return R.ok(service.getDetail(id));
    }

}
