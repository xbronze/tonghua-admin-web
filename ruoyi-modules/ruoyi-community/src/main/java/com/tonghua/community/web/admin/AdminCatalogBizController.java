package com.tonghua.community.web.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.tonghua.community.module.catalog.api.dto.RescheduleApplyVO;
import com.tonghua.community.module.catalog.api.dto.RescheduleAuditReq;
import com.tonghua.community.module.catalog.api.dto.SessionGenerateReq;
import com.tonghua.community.module.catalog.service.CatalogBizService;

import java.util.List;

/**
 * 后台课程排期扩展管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/catalog")
public class AdminCatalogBizController extends BaseController {

    private final CatalogBizService catalogBizService;

    /**
     * 修改课程状态。
     *
     * @param id     课程主键
     * @param status 目标状态
     * @return 操作结果
     */
    @SaCheckPermission("community:course:edit")
    @Log(title = "课程状态", businessType = BusinessType.UPDATE)
    @PutMapping("/course/{id}/status/{status}")
    public R<Void> changeCourseStatus(@PathVariable Long id, @PathVariable String status) {
        catalogBizService.updateCourseStatus(id, status);
        return R.ok();
    }

    /**
     * 批量排课。
     *
     * @param req 排课参数
     * @return 生成条数
     */
    @SaCheckPermission("community:session:add")
    @Log(title = "批量排课", businessType = BusinessType.INSERT)
    @PostMapping("/session/generate")
    public R<Integer> generateSessions(@Validated @RequestBody SessionGenerateReq req) {
        return R.ok(catalogBizService.generateSessions(req));
    }

    /**
     * 取消时段。
     *
     * @param id     时段主键
     * @param reason 取消原因
     * @return 操作结果
     */
    @SaCheckPermission("community:session:edit")
    @Log(title = "取消时段", businessType = BusinessType.UPDATE)
    @PutMapping("/session/{id}/cancel")
    public R<Void> cancelSession(@PathVariable Long id, @RequestParam(required = false) String reason) {
        catalogBizService.cancelSession(id, reason);
        return R.ok();
    }

    /**
     * 取消班期。
     *
     * @param id     班期主键
     * @param reason 取消原因
     * @return 操作结果
     */
    @SaCheckPermission("community:term:edit")
    @Log(title = "取消班期", businessType = BusinessType.UPDATE)
    @PutMapping("/term/{id}/cancel")
    public R<Void> cancelTerm(@PathVariable Long id, @RequestParam(required = false) String reason) {
        catalogBizService.cancelTerm(id, reason);
        return R.ok();
    }

    /**
     * 查询老师调课申请。
     *
     * @param teacherId 老师
     * @return 申请列表
     */
    @SaCheckPermission("community:reschedule:list")
    @GetMapping("/reschedule/teacher/{teacherId}")
    public R<List<RescheduleApplyVO>> listReschedule(@PathVariable Long teacherId) {
        return R.ok(catalogBizService.listRescheduleByTeacher(teacherId));
    }

    /**
     * 审核调课申请。
     *
     * @param req 审核信息
     * @return 操作结果
     */
    @SaCheckPermission("community:reschedule:audit")
    @Log(title = "调课审核", businessType = BusinessType.UPDATE)
    @PutMapping("/reschedule/audit")
    public R<Void> auditReschedule(@Validated @RequestBody RescheduleAuditReq req) {
        catalogBizService.auditReschedule(req, LoginHelper.getUserId());
        return R.ok();
    }

}
