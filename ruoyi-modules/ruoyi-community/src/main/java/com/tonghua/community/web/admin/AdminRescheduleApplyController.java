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
import com.tonghua.community.module.catalog.api.dto.RescheduleApplyReq;
import com.tonghua.community.module.catalog.api.dto.RescheduleApplyVO;
import com.tonghua.community.module.catalog.service.RescheduleApplyService;

/**
 * 后台调课申请管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/reschedule")
public class AdminRescheduleApplyController extends BaseController {

    private final RescheduleApplyService service;

    /**
     * 分页查询调课申请。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    @SaCheckPermission("community:reschedule:list")
    @GetMapping("/list")
    public R<PageResult<RescheduleApplyVO>> list(RescheduleApplyReq req, PageQuery pageQuery) {
        return R.ok(service.page(req, pageQuery));
    }

    /**
     * 查询调课申请详情。
     *
     * @param id 主键
     * @return 详情
     */
    @SaCheckPermission("community:reschedule:query")
    @GetMapping("/{id}")
    public R<RescheduleApplyVO> getInfo(@PathVariable Long id) {
        return R.ok(service.getDetail(id));
    }

}
