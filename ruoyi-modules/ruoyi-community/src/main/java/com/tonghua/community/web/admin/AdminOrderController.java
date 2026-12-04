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
import com.tonghua.community.module.trade.api.dto.OrderReq;
import com.tonghua.community.module.trade.api.dto.OrderVO;
import com.tonghua.community.module.trade.service.OrderService;
import com.tonghua.community.module.trade.service.TradeBizService;

/**
 * 后台统一订单管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/order")
public class AdminOrderController extends BaseController {

    private final OrderService service;
    private final TradeBizService tradeBizService;

    /**
     * 分页查询统一订单。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    @SaCheckPermission("community:order:list")
    @GetMapping("/list")
    public R<PageResult<OrderVO>> list(OrderReq req, PageQuery pageQuery) {
        return R.ok(service.page(req, pageQuery));
    }

    /**
     * 查询统一订单详情。
     *
     * @param id 主键
     * @return 详情
     */
    @SaCheckPermission("community:order:query")
    @GetMapping("/{id}")
    public R<OrderVO> getInfo(@PathVariable Long id) {
        return R.ok(service.getDetail(id));
    }

    /**
     * 管理员取消待支付订单。
     *
     * @param id 订单主键
     * @return 操作结果
     */
    @SaCheckPermission("community:order:edit")
    @Log(title = "订单管理", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/cancel")
    public R<Void> cancel(@PathVariable Long id) {
        tradeBizService.cancelOrder(id, null);
        return R.ok();
    }

}
