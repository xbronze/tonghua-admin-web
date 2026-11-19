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
import com.tonghua.community.module.asset.api.dto.AstMonthlyUsageReq;
import com.tonghua.community.module.asset.api.dto.AstMonthlyUsageVO;
import com.tonghua.community.module.asset.service.AstMonthlyUsageService;

/**
 * 后台月卡日用量管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/monthly-usage")
public class AdminAstMonthlyUsageController extends BaseController {

    private final AstMonthlyUsageService service;

    /**
     * 分页查询月卡日用量。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    @SaCheckPermission("community:monthly-usage:list")
    @GetMapping("/list")
    public R<PageResult<AstMonthlyUsageVO>> list(AstMonthlyUsageReq req, PageQuery pageQuery) {
        return R.ok(service.page(req, pageQuery));
    }

    /**
     * 查询月卡日用量详情。
     *
     * @param id 主键
     * @return 详情
     */
    @SaCheckPermission("community:monthly-usage:query")
    @GetMapping("/{id}")
    public R<AstMonthlyUsageVO> getInfo(@PathVariable Long id) {
        return R.ok(service.getDetail(id));
    }

}
