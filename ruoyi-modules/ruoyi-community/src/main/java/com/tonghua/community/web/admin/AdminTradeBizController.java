package com.tonghua.community.web.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.tonghua.community.module.trade.api.dto.CouponBatchIssueReq;
import com.tonghua.community.module.trade.api.dto.CouponIssueReq;
import com.tonghua.community.module.trade.api.dto.DistributorAuditReq;
import com.tonghua.community.module.trade.api.dto.RefundAuditReq;
import com.tonghua.community.module.trade.api.dto.WithdrawAuditReq;
import com.tonghua.community.module.trade.service.TradeBizService;

/**
 * 后台交易扩展管理。
 *
 * @author tonghua
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/trade")
public class AdminTradeBizController extends BaseController {

    private final TradeBizService tradeBizService;

    /**
     * 后台取消订单。
     *
     * @param id 订单主键
     * @return 操作结果
     */
    @SaCheckPermission("community:order:edit")
    @Log(title = "取消订单", businessType = BusinessType.UPDATE)
    @PutMapping("/order/{id}/cancel")
    public R<Void> cancelOrder(@PathVariable Long id) {
        tradeBizService.cancelOrder(id, null);
        return R.ok();
    }

    /**
     * 审核退款。
     *
     * @param req 审核请求
     * @return 操作结果
     */
    @SaCheckPermission("community:refund:audit")
    @Log(title = "退款审核", businessType = BusinessType.UPDATE)
    @PutMapping("/refund/audit")
    public R<Void> auditRefund(@Validated @RequestBody RefundAuditReq req) {
        tradeBizService.auditRefund(req);
        return R.ok();
    }

    /**
     * 发放优惠券。
     *
     * @param req 发券请求
     * @return 用户券主键
     */
    @SaCheckPermission("community:coupon:issue")
    @Log(title = "发放优惠券", businessType = BusinessType.INSERT)
    @PostMapping("/coupon/issue")
    public R<Long> issueCoupon(@Validated @RequestBody CouponIssueReq req) {
        return R.ok(tradeBizService.issueCoupon(req));
    }

    /**
     * 批量发放优惠券。
     *
     * @param req 批量发券请求
     * @return 实际发放数量
     */
    @SaCheckPermission("community:coupon:issue")
    @Log(title = "批量发放优惠券", businessType = BusinessType.INSERT)
    @PostMapping("/coupon/issue-batch")
    public R<Integer> issueCouponBatch(@Validated @RequestBody CouponBatchIssueReq req) {
        return R.ok(tradeBizService.issueCouponBatch(req));
    }

    /**
     * 审核提现。
     *
     * @param req 审核请求
     * @param pay 是否直接打款
     * @return 操作结果
     */
    @SaCheckPermission("community:withdraw:audit")
    @Log(title = "提现审核", businessType = BusinessType.UPDATE)
    @PutMapping("/withdraw/audit")
    public R<Void> auditWithdraw(@Validated @RequestBody WithdrawAuditReq req,
                                 @RequestParam(defaultValue = "false") boolean pay) {
        tradeBizService.auditWithdraw(req, LoginHelper.getUserId(), pay);
        return R.ok();
    }

    /**
     * 审核分销员。
     *
     * @param req 审核请求
     * @return 操作结果
     */
    @SaCheckPermission("community:distributor:audit")
    @Log(title = "分销员审核", businessType = BusinessType.UPDATE)
    @PutMapping("/distributor/audit")
    public R<Void> auditDistributor(@Validated @RequestBody DistributorAuditReq req) {
        tradeBizService.auditDistributor(req, LoginHelper.getUserId());
        return R.ok();
    }

    /**
     * 佣金转可提现。
     *
     * @param id 佣金主键
     * @return 操作结果
     */
    @SaCheckPermission("community:commission:edit")
    @Log(title = "佣金结算", businessType = BusinessType.UPDATE)
    @PutMapping("/commission/{id}/settle")
    public R<Void> settleCommission(@PathVariable Long id) {
        tradeBizService.settleCommission(id);
        return R.ok();
    }

    /**
     * 修改团购活动状态。
     *
     * @param id     活动主键
     * @param status 目标状态
     * @return 操作结果
     */
    @SaCheckPermission("community:groupbuy:edit")
    @Log(title = "团购活动状态", businessType = BusinessType.UPDATE)
    @PutMapping("/groupbuy/{id}/status/{status}")
    public R<Void> changeGroupbuyStatus(@PathVariable Long id, @PathVariable String status) {
        tradeBizService.updateGroupbuyStatus(id, status);
        return R.ok();
    }

    /**
     * 团购订单自提核销。
     *
     * @param id 团购订单主键
     * @return 操作结果
     */
    @SaCheckPermission("community:groupbuy-order:edit")
    @Log(title = "团购自提核销", businessType = BusinessType.UPDATE)
    @PutMapping("/groupbuy-order/{id}/pickup")
    public R<Void> pickupGroupbuyOrder(@PathVariable Long id) {
        tradeBizService.pickupGroupbuyOrder(id, LoginHelper.getUserId());
        return R.ok();
    }

    /**
     * 重试交易补偿。
     *
     * @param id 补偿记录主键
     * @return 操作结果
     */
    @SaCheckPermission("community:compensation:edit")
    @Log(title = "交易补偿重试", businessType = BusinessType.UPDATE)
    @PutMapping("/compensation/{id}/retry")
    public R<Void> retryCompensation(@PathVariable Long id) {
        tradeBizService.retryCompensation(id);
        return R.ok();
    }

}
