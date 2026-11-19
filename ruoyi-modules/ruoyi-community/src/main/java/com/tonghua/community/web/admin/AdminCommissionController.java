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
import com.tonghua.community.module.trade.api.dto.CommissionReq;
import com.tonghua.community.module.trade.api.dto.CommissionVO;
import com.tonghua.community.module.trade.service.CommissionService;

/**
 * 后台佣金管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/commission")
public class AdminCommissionController extends BaseController {

    private final CommissionService service;

    /**
     * 分页查询佣金。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    @SaCheckPermission("community:commission:list")
    @GetMapping("/list")
    public R<PageResult<CommissionVO>> list(CommissionReq req, PageQuery pageQuery) {
        return R.ok(service.page(req, pageQuery));
    }

    /**
     * 查询佣金详情。
     *
     * @param id 主键
     * @return 详情
     */
    @SaCheckPermission("community:commission:query")
    @GetMapping("/{id}")
    public R<CommissionVO> getInfo(@PathVariable Long id) {
        return R.ok(service.getDetail(id));
    }

}
