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
import com.tonghua.community.module.trade.api.dto.WithdrawApplyReq;
import com.tonghua.community.module.trade.api.dto.WithdrawApplyVO;
import com.tonghua.community.module.trade.service.WithdrawApplyService;

/**
 * 后台提现申请管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/withdraw")
public class AdminWithdrawApplyController extends BaseController {

    private final WithdrawApplyService service;

    /**
     * 分页查询提现申请。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    @SaCheckPermission("community:withdraw:list")
    @GetMapping("/list")
    public R<PageResult<WithdrawApplyVO>> list(WithdrawApplyReq req, PageQuery pageQuery) {
        return R.ok(service.page(req, pageQuery));
    }

    /**
     * 查询提现申请详情。
     *
     * @param id 主键
     * @return 详情
     */
    @SaCheckPermission("community:withdraw:query")
    @GetMapping("/{id}")
    public R<WithdrawApplyVO> getInfo(@PathVariable Long id) {
        return R.ok(service.getDetail(id));
    }

}
