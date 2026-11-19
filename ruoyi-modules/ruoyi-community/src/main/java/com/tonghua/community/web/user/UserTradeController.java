package com.tonghua.community.web.user;

import cn.dev33.satoken.annotation.SaIgnore;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.mybatis.core.page.PageQuery;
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
import com.tonghua.community.module.trade.api.dto.AssetProductReq;
import com.tonghua.community.module.trade.api.dto.AssetProductVO;
import com.tonghua.community.module.trade.api.dto.CouponReq;
import com.tonghua.community.module.trade.api.dto.CouponVO;
import com.tonghua.community.module.trade.api.dto.GroupbuyActivityReq;
import com.tonghua.community.module.trade.api.dto.GroupbuyActivityVO;
import com.tonghua.community.module.trade.api.dto.OrderCreateReq;
import com.tonghua.community.module.trade.api.dto.OrderRefundApplyReq;
import com.tonghua.community.module.trade.api.dto.OrderVO;
import com.tonghua.community.module.trade.api.dto.RechargePlanReq;
import com.tonghua.community.module.trade.api.dto.RechargePlanVO;
import com.tonghua.community.module.trade.service.AssetProductService;
import com.tonghua.community.module.trade.service.CouponService;
import com.tonghua.community.module.trade.service.GroupbuyActivityService;
import com.tonghua.community.module.trade.service.RechargePlanService;
import com.tonghua.community.module.trade.service.TradeBizService;

/**
 * 小程序交易接口。
 *
 * @author tonghua
 */
@SaIgnore
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/user/trade")
public class UserTradeController extends BaseController {

    private final TradeBizService tradeBizService;
    private final AssetProductService assetProductService;
    private final RechargePlanService rechargePlanService;
    private final CouponService couponService;
    private final GroupbuyActivityService groupbuyActivityService;

    /**
     * 卡种商品列表。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 商品分页结果
     */
    @GetMapping("/product/list")
    public R<PageResult<AssetProductVO>> productList(AssetProductReq req, PageQuery pageQuery) {
        return R.ok(assetProductService.page(req, pageQuery));
    }

    /**
     * 充值档位列表。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 档位分页结果
     */
    @GetMapping("/recharge/list")
    public R<PageResult<RechargePlanVO>> rechargeList(RechargePlanReq req, PageQuery pageQuery) {
        return R.ok(rechargePlanService.page(req, pageQuery));
    }

    /**
     * 团购活动列表。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 活动分页结果
     */
    @GetMapping("/groupbuy/list")
    public R<PageResult<GroupbuyActivityVO>> groupbuyList(GroupbuyActivityReq req, PageQuery pageQuery) {
        return R.ok(groupbuyActivityService.page(req, pageQuery));
    }

    /**
     * 创建订单。
     *
     * @param req 下单请求
     * @return 订单主键
     */
    @PostMapping("/order")
    public R<Long> createOrder(@Validated @RequestBody OrderCreateReq req) {
        return R.ok(tradeBizService.createOrder(req));
    }

    /**
     * 支付订单。
     *
     * @param id        订单主键
     * @param accountId 账号
     * @return 操作结果
     */
    @PostMapping("/order/{id}/pay")
    public R<Void> payOrder(@PathVariable Long id, @RequestParam Long accountId) {
        tradeBizService.payOrder(id, accountId);
        return R.ok();
    }

    /**
     * 取消订单。
     *
     * @param id        订单主键
     * @param accountId 账号
     * @return 操作结果
     */
    @PutMapping("/order/{id}/cancel")
    public R<Void> cancelOrder(@PathVariable Long id, @RequestParam Long accountId) {
        tradeBizService.cancelOrder(id, accountId);
        return R.ok();
    }

    /**
     * 我的订单。
     *
     * @param accountId 账号
     * @param status    状态，可为空
     * @param pageQuery 分页参数
     * @return 订单分页结果
     */
    @GetMapping("/order/my")
    public R<PageResult<OrderVO>> myOrders(@RequestParam Long accountId,
                                           @RequestParam(required = false) String status,
                                           PageQuery pageQuery) {
        return R.ok(tradeBizService.pageMy(accountId, status, pageQuery));
    }

    /**
     * 申请退款。
     *
     * @param req 退款申请
     * @return 退款单主键
     */
    @PostMapping("/refund")
    public R<Long> applyRefund(@Validated @RequestBody OrderRefundApplyReq req) {
        return R.ok(tradeBizService.applyRefund(req));
    }

    /**
     * 我的优惠券。
     *
     * @param req       查询条件
     * @param pageQuery 分页参数
     * @return 优惠券分页结果
     */
    @GetMapping("/coupon/my")
    public R<PageResult<CouponVO>> myCoupons(CouponReq req, PageQuery pageQuery) {
        return R.ok(couponService.page(req, pageQuery));
    }

}
