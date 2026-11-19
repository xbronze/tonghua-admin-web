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
import com.tonghua.community.module.sysconfig.api.dto.AuditLogReq;
import com.tonghua.community.module.sysconfig.api.dto.AuditLogVO;
import com.tonghua.community.module.sysconfig.service.AuditLogService;

/**
 * 后台操作审计日志管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/audit-log")
public class AdminAuditLogController extends BaseController {

    private final AuditLogService service;

    /**
     * 分页查询操作审计日志。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    @SaCheckPermission("community:audit-log:list")
    @GetMapping("/list")
    public R<PageResult<AuditLogVO>> list(AuditLogReq req, PageQuery pageQuery) {
        return R.ok(service.page(req, pageQuery));
    }

    /**
     * 查询操作审计日志详情。
     *
     * @param id 主键
     * @return 详情
     */
    @SaCheckPermission("community:audit-log:query")
    @GetMapping("/{id}")
    public R<AuditLogVO> getInfo(@PathVariable Long id) {
        return R.ok(service.getDetail(id));
    }

}
