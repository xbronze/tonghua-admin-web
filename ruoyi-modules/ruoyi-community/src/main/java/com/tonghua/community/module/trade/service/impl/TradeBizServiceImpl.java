package com.tonghua.community.module.trade.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.tonghua.community.common.enums.ErrorCode;
import com.tonghua.community.module.account.entity.Account;
import com.tonghua.community.module.account.mapper.AccountMapper;
import com.tonghua.community.module.asset.entity.AstAccount;
import com.tonghua.community.module.asset.mapper.AstAccountMapper;
import com.tonghua.community.module.asset.service.AssetOpsService;
import com.tonghua.community.module.booking.entity.Booking;
import com.tonghua.community.module.booking.mapper.BookingMapper;
import com.tonghua.community.module.catalog.entity.ClassTerm;
import com.tonghua.community.module.catalog.entity.Course;
import com.tonghua.community.module.catalog.entity.CourseSession;
import com.tonghua.community.module.catalog.mapper.ClassTermMapper;
import com.tonghua.community.module.catalog.mapper.CourseMapper;
import com.tonghua.community.module.catalog.mapper.CourseSessionMapper;
import com.tonghua.community.module.trade.api.dto.CouponBatchIssueReq;
import com.tonghua.community.module.trade.api.dto.CouponClaimableVO;
import com.tonghua.community.module.trade.api.dto.CouponIssueReq;
import com.tonghua.community.module.trade.api.dto.DistributorAuditReq;
import com.tonghua.community.module.trade.api.dto.OrderCreateReq;
import com.tonghua.community.module.trade.api.dto.OrderRefundApplyReq;
import com.tonghua.community.module.trade.api.dto.OrderVO;
import com.tonghua.community.module.trade.api.dto.RefundAuditReq;
import com.tonghua.community.module.trade.api.dto.WithdrawAuditReq;
import com.tonghua.community.module.trade.api.dto.WithdrawSubmitReq;
import com.tonghua.community.module.trade.entity.AssetProduct;
import com.tonghua.community.module.trade.entity.Commission;
import com.tonghua.community.module.trade.entity.Coupon;
import com.tonghua.community.module.trade.entity.CouponTemplate;
import com.tonghua.community.module.trade.entity.Distributor;
import com.tonghua.community.module.trade.entity.GroupbuyActivity;
import com.tonghua.community.module.trade.entity.GroupbuyGroup;
import com.tonghua.community.module.trade.entity.GroupbuyOrder;
import com.tonghua.community.module.trade.entity.Order;
import com.tonghua.community.module.trade.entity.OrderRefund;
import com.tonghua.community.module.trade.entity.PaymentRecord;
import com.tonghua.community.module.trade.entity.RechargePlan;
import com.tonghua.community.module.trade.entity.TradeCompensation;
import com.tonghua.community.module.trade.entity.WithdrawApply;
import com.tonghua.community.module.trade.mapper.AssetProductMapper;
import com.tonghua.community.module.trade.mapper.CommissionMapper;
import com.tonghua.community.module.trade.mapper.CouponMapper;
import com.tonghua.community.module.trade.mapper.CouponTemplateMapper;
import com.tonghua.community.module.trade.mapper.DistributorMapper;
import com.tonghua.community.module.trade.mapper.GroupbuyActivityMapper;
import com.tonghua.community.module.trade.mapper.GroupbuyGroupMapper;
import com.tonghua.community.module.trade.mapper.GroupbuyOrderMapper;
import com.tonghua.community.module.trade.mapper.OrderMapper;
import com.tonghua.community.module.trade.mapper.OrderRefundMapper;
import com.tonghua.community.module.trade.mapper.PaymentRecordMapper;
import com.tonghua.community.module.trade.mapper.RechargePlanMapper;
import com.tonghua.community.module.trade.mapper.TradeCompensationMapper;
import com.tonghua.community.module.trade.mapper.WithdrawApplyMapper;
import com.tonghua.community.module.trade.service.TradeBizService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 交易业务服务实现。
 *
 * @author tonghua
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TradeBizServiceImpl implements TradeBizService {

    private static final String ORDER_PENDING = "PENDING";
    private static final String ORDER_PAID = "PAID";
    private static final String ORDER_COMPLETED = "COMPLETED";
    private static final String ORDER_CANCELLED = "CANCELLED";
    private static final String ORDER_REFUNDING = "REFUNDING";
    private static final String ORDER_REFUNDED = "REFUNDED";
    private static final String COUPON_UNUSED = "UNUSED";
    private static final String COUPON_LOCKED = "LOCKED";
    private static final String COUPON_USED = "USED";
    private static final String ASSET_CARD = "CARD";
    private static final String ASSET_MONTHLY = "MONTHLY";
    private static final String ASSET_SINGLE = "SINGLE";
    private static final String BOOKING_BOOKED = "BOOKED";
    private static final String BOOKING_COMPLETED = "COMPLETED";
    private static final String BOOKING_NO_SHOW = "NO_SHOW";
    private static final String BOOKING_CANCELLED = "CANCELLED";
    private static final String CANCEL_TYPE_REFUND = "REFUND";
    /** 单次课可退款的最小提前时长（小时），对应配置 booking.refund_hours_single 默认值 */
    private static final int SINGLE_REFUND_HOURS = 24;

    private final OrderMapper orderMapper;
    private final PaymentRecordMapper paymentRecordMapper;
    private final OrderRefundMapper orderRefundMapper;
    private final AssetProductMapper productMapper;
    private final RechargePlanMapper rechargePlanMapper;
    private final CouponTemplateMapper couponTemplateMapper;
    private final CouponMapper couponMapper;
    private final GroupbuyActivityMapper groupbuyActivityMapper;
    private final GroupbuyGroupMapper groupbuyGroupMapper;
    private final GroupbuyOrderMapper groupbuyOrderMapper;
    private final DistributorMapper distributorMapper;
    private final CommissionMapper commissionMapper;
    private final WithdrawApplyMapper withdrawApplyMapper;
    private final TradeCompensationMapper compensationMapper;
    private final ClassTermMapper termMapper;
    private final CourseMapper courseMapper;
    private final AssetOpsService assetOpsService;
    private final AstAccountMapper assetAccountMapper;
    private final AccountMapper accountMapper;
    private final BookingMapper bookingMapper;
    private final CourseSessionMapper courseSessionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrder(OrderCreateReq req) {
        if (StringUtils.isNotBlank(req.getIdemKey())) {
            Order existing = orderMapper.selectOne(Wrappers.<Order>lambdaQuery()
                .eq(Order::getIdemKey, req.getIdemKey())
                .last("limit 1"));
            if (existing != null) {
                return existing.getId();
            }
        }
        int qty = req.getQty() == null || req.getQty() < 1 ? 1 : req.getQty();
        String type = req.getOrderType().toUpperCase();
        long goodsAmount;
        if ("CARD".equals(type) || "MONTHLY".equals(type) || "SINGLE".equals(type)) {
            AssetProduct product = productMapper.selectById(req.getBizId());
            if (product == null || !"ON_SALE".equals(product.getStatus())) {
                throw ErrorCode.COURSE_NOT_AVAILABLE.exception();
            }
            goodsAmount = product.getPrice() * qty;
        } else if ("RECHARGE".equals(type)) {
            RechargePlan plan = rechargePlanMapper.selectById(req.getBizId());
            if (plan == null || !"ENABLED".equals(plan.getStatus())) {
                throw ErrorCode.DATA_NOT_FOUND.exception();
            }
            goodsAmount = plan.getPayAmount();
        } else if ("TERM".equals(type)) {
            Long termId = req.getTermId() != null ? req.getTermId() : req.getBizId();
            ClassTerm term = termMapper.selectById(termId);
            if (term == null) {
                throw ErrorCode.DATA_NOT_FOUND.exception();
            }
            if (!"ENROLLING".equals(term.getStatus())) {
                throw ErrorCode.TERM_NOT_ENROLLING.exception();
            }
            if (term.getEnrollDeadline() != null && term.getEnrollDeadline().isBefore(LocalDateTime.now())) {
                throw ErrorCode.TERM_NOT_ENROLLING.exception();
            }
            // 公益/免费班期不走订单购买流程，应走课次预约接口
            if (term.getPrice() == null || term.getPrice() == 0L) {
                throw new org.dromara.common.core.exception.ServiceException(
                    "公益班期请直接预约课次", ErrorCode.PARAM_INVALID.getCode());
            }
            goodsAmount = term.getPrice() * qty;
        } else if ("GROUPBUY".equals(type)) {
            GroupbuyActivity activity = groupbuyActivityMapper.selectById(req.getBizId());
            if (activity == null || !"ON_SALE".equals(activity.getStatus())) {
                throw ErrorCode.DATA_NOT_FOUND.exception();
            }
            long price = "SINGLE".equals(activity.getMode()) ? nvl(activity.getSinglePrice())
                : nvl(activity.getGroupPrice());
            goodsAmount = price * qty;
        } else {
            throw ErrorCode.PARAM_INVALID.exception();
        }
        long couponDiscount = 0L;
        Coupon coupon = null;
        if (req.getCouponId() != null) {
            coupon = couponMapper.selectById(req.getCouponId());
            if (coupon == null || !req.getAccountId().equals(coupon.getAccountId())) {
                throw ErrorCode.COUPON_INVALID.exception();
            }
            if (COUPON_LOCKED.equals(coupon.getStatus())) {
                throw ErrorCode.COUPON_LOCKED.exception();
            }
            if (COUPON_USED.equals(coupon.getStatus())) {
                throw ErrorCode.COUPON_USED.exception();
            }
            if (!COUPON_UNUSED.equals(coupon.getStatus())) {
                throw ErrorCode.COUPON_INVALID.exception();
            }
            if (coupon.getValidTo() != null && !coupon.getValidTo().isAfter(LocalDateTime.now())) {
                throw ErrorCode.COUPON_EXPIRED.exception();
            }
            if (nvl(coupon.getThresholdAmount()) > goodsAmount) {
                throw ErrorCode.COUPON_THRESHOLD_NOT_MET.exception();
            }
            CouponTemplate template = couponTemplateMapper.selectById(coupon.getTemplateId());
            String applyScope = template == null || StringUtils.isBlank(template.getApplyScope())
                ? "ALL" : template.getApplyScope();
            if (!couponScopeMatches(applyScope, type)) {
                throw ErrorCode.COUPON_SCOPE_MISMATCH.exception();
            }
            if (coupon.getFaceValue() != null) {
                couponDiscount = coupon.getFaceValue();
            } else if (coupon.getDiscountRate() != null) {
                couponDiscount = Math.round(goodsAmount * (1 - coupon.getDiscountRate().doubleValue()));
            }
            couponDiscount = Math.min(couponDiscount, goodsAmount);
        }
        long balanceDeduct = req.getBalanceDeduct() == null ? 0L : req.getBalanceDeduct();
        if (balanceDeduct < 0) {
            balanceDeduct = 0;
        }
        long maxBalance = goodsAmount - couponDiscount;
        balanceDeduct = Math.min(balanceDeduct, maxBalance);
        if (balanceDeduct > assetOpsService.balanceOf(req.getAccountId())) {
            throw ErrorCode.BALANCE_INSUFFICIENT.exception();
        }
        long payAmount = goodsAmount - couponDiscount - balanceDeduct;
        Order order = new Order();
        order.setOrderNo(generateNo("OD"));
        order.setAccountId(req.getAccountId());
        order.setCommunityId(req.getCommunityId());
        order.setOrderType(type);
        order.setBizId(req.getBizId());
        order.setTermId(req.getTermId());
        order.setRelatedId(req.getRelatedId());
        order.setRelatedName(req.getRelatedName());
        order.setQty(qty);
        order.setGoodsAmount(goodsAmount);
        order.setCouponId(req.getCouponId());
        order.setCouponDiscount(couponDiscount);
        order.setBalanceDeduct(balanceDeduct);
        order.setPayAmount(payAmount);
        order.setFreightAmount(0L);
        order.setStatus(ORDER_PENDING);
        order.setIdemKey(req.getIdemKey());
        orderMapper.insert(order);
        if (coupon != null) {
            couponMapper.update(null, Wrappers.<Coupon>lambdaUpdate()
                .set(Coupon::getStatus, COUPON_LOCKED)
                .set(Coupon::getLockedOrderNo, order.getOrderNo())
                .eq(Coupon::getId, coupon.getId()));
        }
        return order.getId();
    }

    /**
     * 判断券适用范围是否覆盖订单类型。
     *
     * @param applyScope 券适用范围：ALL/COURSE/GROUPBUY/RECHARGE
     * @param orderType  订单类型
     * @return true 可用
     */
    private boolean couponScopeMatches(String applyScope, String orderType) {
        if ("ALL".equals(applyScope)) {
            return true;
        }
        if ("COURSE".equals(applyScope)) {
            return ASSET_SINGLE.equals(orderType) || ASSET_CARD.equals(orderType)
                || ASSET_MONTHLY.equals(orderType) || "TERM".equals(orderType);
        }
        return applyScope.equals(orderType);
    }

    /**
     * 解析赠送券模板 ID，兼容逗号分隔与 JSON 数组两种存储形式。
     *
     * @param raw 模板 ID 原始文本
     * @return 模板 ID 列表
     */
    private List<Long> parseCouponTemplateIds(String raw) {
        if (StringUtils.isBlank(raw)) {
            return List.of();
        }
        List<Long> ids = new ArrayList<>();
        String text = raw.replace("[", "").replace("]", "").replace("\"", "");
        for (String part : text.split(",")) {
            String value = part.trim();
            if (StringUtils.isBlank(value)) {
                continue;
            }
            try {
                ids.add(Long.parseLong(value));
            } catch (NumberFormatException ignored) {
                // 忽略非法模板 ID
            }
        }
        return ids;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payOrder(Long orderId, Long accountId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw ErrorCode.ORDER_NOT_FOUND.exception();
        }
        if (!order.getAccountId().equals(accountId)) {
            throw ErrorCode.ORDER_NOT_FOUND.exception();
        }
        if (!ORDER_PENDING.equals(order.getStatus())) {
            throw ErrorCode.ORDER_STATE_NOT_ALLOWED.exception();
        }
        if (order.getBalanceDeduct() != null && order.getBalanceDeduct() > 0) {
            assetOpsService.changeBalance(order.getAccountId(), -order.getBalanceDeduct(), "CONSUME",
                "ORDER", order.getId(), "订单余额抵扣", "balance:ORDER:" + order.getId());
        }
        LocalDateTime now = LocalDateTime.now();
        orderMapper.update(null, Wrappers.<Order>lambdaUpdate()
            .set(Order::getStatus, ORDER_PAID)
            .set(Order::getPaidAt, now)
            .eq(Order::getId, order.getId()));
        PaymentRecord record = new PaymentRecord();
        record.setOutTradeNo("PAY" + order.getOrderNo());
        record.setOrderId(order.getId());
        record.setOrderNo(order.getOrderNo());
        record.setAccountId(order.getAccountId());
        record.setAmount(order.getPayAmount());
        record.setChannel("WXPAY");
        record.setStatus("SUCCESS");
        record.setPaidAt(now);
        paymentRecordMapper.insert(record);
        grantOrderBenefits(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long orderId, Long accountId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw ErrorCode.ORDER_NOT_FOUND.exception();
        }
        if (accountId != null && !order.getAccountId().equals(accountId)) {
            throw ErrorCode.ORDER_NOT_FOUND.exception();
        }
        if (!ORDER_PENDING.equals(order.getStatus())) {
            throw ErrorCode.ORDER_STATE_NOT_ALLOWED.exception();
        }
        orderMapper.update(null, Wrappers.<Order>lambdaUpdate()
            .set(Order::getStatus, ORDER_CANCELLED)
            .set(Order::getClosedAt, LocalDateTime.now())
            .set(Order::getCloseReason, "用户取消")
            .eq(Order::getId, orderId));
        if (order.getCouponId() != null) {
            couponMapper.update(null, Wrappers.<Coupon>lambdaUpdate()
                .set(Coupon::getStatus, COUPON_UNUSED)
                .set(Coupon::getLockedOrderNo, null)
                .eq(Coupon::getId, order.getCouponId())
                .eq(Coupon::getStatus, COUPON_LOCKED));
        }
    }

    @Override
    public PageResult<OrderVO> pageMy(Long accountId, String status, PageQuery pageQuery) {
        Page<OrderVO> page = orderMapper.selectVoPage(pageQuery.build(), Wrappers.<Order>lambdaQuery()
            .eq(Order::getAccountId, accountId)
            .eq(StringUtils.isNotBlank(status), Order::getStatus, status)
            .orderByDesc(Order::getId));
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long applyRefund(OrderRefundApplyReq req) {
        Order order = orderMapper.selectById(req.getOrderId());
        if (order == null) {
            throw ErrorCode.ORDER_NOT_FOUND.exception();
        }
        if (!order.getAccountId().equals(req.getAccountId())) {
            throw ErrorCode.ORDER_NOT_FOUND.exception();
        }
        if (!ORDER_PAID.equals(order.getStatus()) && !ORDER_COMPLETED.equals(order.getStatus())) {
            throw ErrorCode.REFUND_NOT_ALLOWED.exception();
        }
        // 按商品类型套用退款矩阵（SRS 8.3）：单次课/次卡/月卡/充值各有不同规则
        checkRefundAllowed(order);
        OrderRefund refund = new OrderRefund();
        refund.setRefundNo(generateNo("RF"));
        refund.setOrderId(order.getId());
        refund.setOrderNo(order.getOrderNo());
        refund.setAccountId(order.getAccountId());
        refund.setRefundAmount(order.getPayAmount());
        refund.setReason(req.getReason());
        refund.setOperatorId(req.getAccountId());
        refund.setStatus("PROCESSING");
        orderRefundMapper.insert(refund);
        orderMapper.update(null, Wrappers.<Order>lambdaUpdate()
            .set(Order::getStatus, ORDER_REFUNDING)
            .eq(Order::getId, order.getId()));
        return refund.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditRefund(RefundAuditReq req) {
        OrderRefund refund = orderRefundMapper.selectById(req.getId());
        if (refund == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        if (!"PROCESSING".equals(refund.getStatus())) {
            throw ErrorCode.STATE_NOT_ALLOWED.exception();
        }
        boolean approved = Boolean.TRUE.equals(req.getApproved());
        orderRefundMapper.update(null, Wrappers.<OrderRefund>lambdaUpdate()
            .set(OrderRefund::getStatus, approved ? "SUCCESS" : "FAILED")
            .set(OrderRefund::getRefundedAt, approved ? LocalDateTime.now() : null)
            .eq(OrderRefund::getId, refund.getId()));
        if (approved) {
            orderMapper.update(null, Wrappers.<Order>lambdaUpdate()
                .set(Order::getStatus, ORDER_REFUNDED)
                .eq(Order::getId, refund.getOrderId()));
            // 退班：撤销该学员在班期下尚未核销的课次预约，并退回班期名额
            revokeTermBookings(orderMapper.selectById(refund.getOrderId()));
        } else {
            orderMapper.update(null, Wrappers.<Order>lambdaUpdate()
                .set(Order::getStatus, ORDER_PAID)
                .eq(Order::getId, refund.getOrderId())
                .eq(Order::getStatus, ORDER_REFUNDING));
        }
    }

    /**
     * 按商品类型套用退款矩阵（SRS 8.3），不通过则抛业务异常。
     * TERM / GROUPBUY 暂沿用原有规则（PAID/COMPLETED 即可申请，由运营二次确认）。
     *
     * @param order 订单
     */
    private void checkRefundAllowed(Order order) {
        String type = order.getOrderType();
        if (ASSET_SINGLE.equals(type)) {
            checkSingleRefund(order);
        } else if (ASSET_CARD.equals(type)) {
            checkCardRefund(order);
        } else if (ASSET_MONTHLY.equals(type)) {
            // 包月制：支付后即进入生效期，生效后不退；到期后亦不退
            throw ErrorCode.REFUND_NOT_ALLOWED.exception();
        } else if ("RECHARGE".equals(type)) {
            // 充值余额不可退
            throw ErrorCode.REFUND_NOT_ALLOWED.exception();
        }
    }

    /**
     * 单次课退款：开课前 24h（含）以上可退；24h 内、已核销、已爽约、已过期不退。
     *
     * @param order 订单
     */
    private void checkSingleRefund(Order order) {
        LocalDateTime now = LocalDateTime.now();
        for (AstAccount asset : listGrantedAssets(order)) {
            if (asset.getValidTo() != null && !asset.getValidTo().isAfter(now)) {
                throw ErrorCode.REFUND_NOT_ALLOWED.exception();
            }
            if (asset.getUsedQty() != null && asset.getUsedQty() > 0) {
                throw ErrorCode.REFUND_NOT_ALLOWED.exception();
            }
            List<Booking> bookings = bookingMapper.selectList(Wrappers.<Booking>lambdaQuery()
                .eq(Booking::getAssetId, asset.getId())
                .in(Booking::getStatus, BOOKING_BOOKED, BOOKING_COMPLETED, BOOKING_NO_SHOW));
            for (Booking booking : bookings) {
                if (BOOKING_COMPLETED.equals(booking.getStatus())
                    || BOOKING_NO_SHOW.equals(booking.getStatus())) {
                    throw ErrorCode.REFUND_NOT_ALLOWED.exception();
                }
                CourseSession session = courseSessionMapper.selectById(booking.getSessionId());
                if (session == null || session.getSessionDate() == null || session.getStartTime() == null) {
                    continue;
                }
                LocalDateTime start = LocalDateTime.of(session.getSessionDate(), session.getStartTime());
                if (!start.isAfter(now.plusHours(SINGLE_REFUND_HOURS))) {
                    throw ErrorCode.REFUND_SINGLE_TOO_LATE.exception(SINGLE_REFUND_HOURS);
                }
            }
        }
    }

    /**
     * 次卡退款：未使用（无进行中/已完成预约、未核销）且未过期可退；
     * 已使用（哪怕一次）或已过期整卡不退。
     *
     * @param order 订单
     */
    private void checkCardRefund(Order order) {
        LocalDateTime now = LocalDateTime.now();
        for (AstAccount asset : listGrantedAssets(order)) {
            if (asset.getValidTo() != null && !asset.getValidTo().isAfter(now)) {
                throw ErrorCode.REFUND_CARD_USED.exception();
            }
            if (asset.getUsedQty() != null && asset.getUsedQty() > 0) {
                throw ErrorCode.REFUND_CARD_USED.exception();
            }
            if (hasActiveOrUsedBooking(asset.getId())) {
                throw ErrorCode.REFUND_CARD_USED.exception();
            }
        }
    }

    /**
     * 查询订单发放的权益账户（按来源订单号关联）。
     *
     * @param order 订单
     * @return 权益账户列表
     */
    private List<AstAccount> listGrantedAssets(Order order) {
        return assetAccountMapper.selectList(Wrappers.<AstAccount>lambdaQuery()
            .eq(AstAccount::getSourceOrderNo, order.getOrderNo()));
    }

    /**
     * 权益是否存在进行中/已完成/已爽约预约（含冻结中的预约）。
     *
     * @param assetId 权益账户 ID
     * @return true 存在
     */
    private boolean hasActiveOrUsedBooking(Long assetId) {
        Long count = bookingMapper.selectCount(Wrappers.<Booking>lambdaQuery()
            .eq(Booking::getAssetId, assetId)
            .in(Booking::getStatus, BOOKING_BOOKED, BOOKING_COMPLETED, BOOKING_NO_SHOW));
        return count != null && count > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long issueCoupon(CouponIssueReq req) {
        CouponTemplate template = couponTemplateMapper.selectById(req.getTemplateId());
        if (template == null || !"ENABLED".equals(template.getStatus())) {
            throw ErrorCode.COUPON_INVALID.exception();
        }
        if (template.getValidTo() != null && !template.getValidTo().isAfter(LocalDateTime.now())) {
            throw ErrorCode.COUPON_INVALID.exception();
        }
        if (template.getTotalQty() != null && template.getIssuedQty() != null
            && template.getIssuedQty() >= template.getTotalQty()) {
            throw ErrorCode.COUPON_INVALID.exception();
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime from = template.getValidFrom() != null ? template.getValidFrom() : now;
        LocalDateTime to = template.getValidTo();
        if (to == null) {
            to = template.getValidDays() != null ? now.plusDays(template.getValidDays()) : now.plusDays(30);
        }
        Coupon coupon = new Coupon();
        coupon.setCouponNo(generateNo("CP"));
        coupon.setTemplateId(template.getId());
        coupon.setAccountId(req.getAccountId());
        coupon.setCouponType(template.getCouponType());
        coupon.setFaceValue(template.getFaceValue());
        coupon.setDiscountRate(template.getDiscountRate());
        coupon.setThresholdAmount(template.getThresholdAmount());
        coupon.setValidFrom(from);
        coupon.setValidTo(to);
        coupon.setStatus(COUPON_UNUSED);
        coupon.setSource(StringUtils.isBlank(req.getSource()) ? "ISSUE" : req.getSource());
        coupon.setBizRefId(req.getBizRefId());
        couponMapper.insert(coupon);
        couponTemplateMapper.update(null, Wrappers.<CouponTemplate>lambdaUpdate()
            .setSql("issued_qty = issued_qty + 1")
            .eq(CouponTemplate::getId, template.getId()));
        return coupon.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int issueCouponBatch(CouponBatchIssueReq req) {
        CouponTemplate template = couponTemplateMapper.selectById(req.getTemplateId());
        if (template == null || !"ENABLED".equals(template.getStatus())) {
            throw ErrorCode.COUPON_INVALID.exception();
        }
        List<Long> accountIds = resolveTargetAccountIds(req);
        if (accountIds.isEmpty()) {
            return 0;
        }
        if (template.getTotalQty() != null) {
            int issuedQty = template.getIssuedQty() == null ? 0 : template.getIssuedQty();
            if (issuedQty + accountIds.size() > template.getTotalQty()) {
                throw ErrorCode.COUPON_STOCK_NOT_ENOUGH.exception();
            }
        }
        String source = StringUtils.isBlank(req.getSource()) ? "ISSUE" : req.getSource();
        int count = 0;
        for (Long accountId : accountIds) {
            CouponIssueReq issueReq = new CouponIssueReq();
            issueReq.setTemplateId(req.getTemplateId());
            issueReq.setAccountId(accountId);
            issueReq.setSource(source);
            issueCoupon(issueReq);
            count++;
        }
        log.info("[发券] 批量发券完成，模板ID：{}，目标账号数：{}，实际发放：{}",
            req.getTemplateId(), accountIds.size(), count);
        return count;
    }

    /**
     * 解析批量发券的目标账号：指定账号优先，其次按社区或全部启用账号。
     *
     * @param req 批量发券请求
     * @return 目标账号 ID 列表
     */
    private List<Long> resolveTargetAccountIds(CouponBatchIssueReq req) {
        if (req.getAccountIds() != null && !req.getAccountIds().isEmpty()) {
            return req.getAccountIds().stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        }
        if (Boolean.TRUE.equals(req.getAllUsers())) {
            return accountMapper.selectList(Wrappers.<Account>lambdaQuery()
                    .eq(Account::getStatus, "ENABLED"))
                .stream().map(Account::getId).toList();
        }
        if (req.getCommunityId() != null) {
            return accountMapper.selectList(Wrappers.<Account>lambdaQuery()
                    .eq(Account::getStatus, "ENABLED")
                    .eq(Account::getCommunityId, req.getCommunityId()))
                .stream().map(Account::getId).toList();
        }
        throw ErrorCode.PARAM_INVALID.exception();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long claimCoupon(Long templateId, Long accountId) {
        CouponTemplate template = couponTemplateMapper.selectById(templateId);
        Account account = accountMapper.selectById(accountId);
        if (template == null || account == null || !"ENABLED".equals(template.getStatus())
            || !Integer.valueOf(1).equals(template.getClaimFlag())) {
            throw ErrorCode.COUPON_CLAIM_NOT_ALLOWED.exception();
        }
        if (template.getClaimCommunityId() != null
            && !template.getClaimCommunityId().equals(account.getCommunityId())) {
            throw ErrorCode.COUPON_COMMUNITY_LIMIT.exception();
        }
        if (isTemplateSoldOut(template)) {
            throw ErrorCode.COUPON_STOCK_NOT_ENOUGH.exception();
        }
        int limit = template.getPerUserLimit() == null || template.getPerUserLimit() < 1
            ? 1 : template.getPerUserLimit();
        if (countTemplateCoupons(templateId, accountId) >= limit) {
            throw ErrorCode.COUPON_CLAIM_LIMIT.exception();
        }
        CouponIssueReq issueReq = new CouponIssueReq();
        issueReq.setTemplateId(templateId);
        issueReq.setAccountId(accountId);
        issueReq.setSource("CLAIM");
        return issueCoupon(issueReq);
    }

    @Override
    public List<CouponClaimableVO> listClaimable(Long accountId) {
        Account account = accountMapper.selectById(accountId);
        if (account == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        LocalDateTime now = LocalDateTime.now();
        List<CouponTemplate> templates = couponTemplateMapper.selectList(Wrappers.<CouponTemplate>lambdaQuery()
            .eq(CouponTemplate::getClaimFlag, 1)
            .eq(CouponTemplate::getStatus, "ENABLED")
            .and(w -> w.isNull(CouponTemplate::getClaimCommunityId)
                .or().eq(CouponTemplate::getClaimCommunityId, account.getCommunityId()))
            .orderByAsc(CouponTemplate::getId));
        List<CouponClaimableVO> result = new ArrayList<>();
        for (CouponTemplate template : templates) {
            if (template.getValidTo() != null && !template.getValidTo().isAfter(now)) {
                continue;
            }
            int limit = template.getPerUserLimit() == null || template.getPerUserLimit() < 1
                ? 1 : template.getPerUserLimit();
            int claimed = (int) countTemplateCoupons(template.getId(), accountId);
            CouponClaimableVO vo = new CouponClaimableVO();
            vo.setTemplateId(template.getId());
            vo.setName(template.getName());
            vo.setCouponType(template.getCouponType());
            vo.setFaceValue(template.getFaceValue());
            vo.setDiscountRate(template.getDiscountRate());
            vo.setThresholdAmount(template.getThresholdAmount());
            vo.setApplyScope(template.getApplyScope());
            vo.setGiftDesc(template.getGiftDesc());
            vo.setValidDays(template.getValidDays());
            vo.setValidTo(template.getValidTo());
            vo.setPerUserLimit(limit);
            vo.setClaimedQty(claimed);
            vo.setClaimable(!isTemplateSoldOut(template) && claimed < limit);
            result.add(vo);
        }
        return result;
    }

    @Override
    public void issueNewUserCoupons(Long accountId) {
        List<CouponTemplate> templates = couponTemplateMapper.selectList(Wrappers.<CouponTemplate>lambdaQuery()
            .eq(CouponTemplate::getNewUserFlag, 1)
            .eq(CouponTemplate::getStatus, "ENABLED"));
        for (CouponTemplate template : templates) {
            try {
                if (isTemplateSoldOut(template) || countTemplateCoupons(template.getId(), accountId) > 0) {
                    continue;
                }
                CouponIssueReq issueReq = new CouponIssueReq();
                issueReq.setTemplateId(template.getId());
                issueReq.setAccountId(accountId);
                issueReq.setSource("REGISTER");
                issueCoupon(issueReq);
            } catch (Exception ex) {
                log.warn("[新人券] 发放失败，模板ID：{}，账号：{}", template.getId(), accountId, ex);
            }
        }
    }

    @Override
    public int issueInviteCoupons(Long inviterId, Long inviteeId) {
        List<CouponTemplate> templates = couponTemplateMapper.selectList(Wrappers.<CouponTemplate>lambdaQuery()
            .eq(CouponTemplate::getInviteFlag, 1)
            .eq(CouponTemplate::getStatus, "ENABLED"));
        int count = 0;
        for (CouponTemplate template : templates) {
            try {
                if (isTemplateSoldOut(template)) {
                    continue;
                }
                Long existed = couponMapper.selectCount(Wrappers.<Coupon>lambdaQuery()
                    .eq(Coupon::getTemplateId, template.getId())
                    .eq(Coupon::getAccountId, inviterId)
                    .eq(Coupon::getSource, "INVITE")
                    .eq(Coupon::getBizRefId, inviteeId));
                if (existed != null && existed > 0) {
                    continue;
                }
                CouponIssueReq issueReq = new CouponIssueReq();
                issueReq.setTemplateId(template.getId());
                issueReq.setAccountId(inviterId);
                issueReq.setSource("INVITE");
                issueReq.setBizRefId(inviteeId);
                issueCoupon(issueReq);
                count++;
            } catch (Exception ex) {
                log.warn("[邀请奖励] 发放失败，模板ID：{}，邀请人：{}，新用户：{}",
                    template.getId(), inviterId, inviteeId, ex);
            }
        }
        return count;
    }

    /**
     * 判断券模板是否已发放完。
     *
     * @param template 券模板
     * @return 是否已发完
     */
    private boolean isTemplateSoldOut(CouponTemplate template) {
        return template.getTotalQty() != null && template.getIssuedQty() != null
            && template.getIssuedQty() >= template.getTotalQty();
    }

    /**
     * 统计某账号已领取某模板的券数量。
     *
     * @param templateId 券模板
     * @param accountId  账号
     * @return 已领取数量
     */
    private long countTemplateCoupons(Long templateId, Long accountId) {
        Long count = couponMapper.selectCount(Wrappers.<Coupon>lambdaQuery()
            .eq(Coupon::getTemplateId, templateId)
            .eq(Coupon::getAccountId, accountId));
        return count == null ? 0 : count;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitWithdraw(WithdrawSubmitReq req) {
        Distributor distributor = distributorMapper.selectOne(Wrappers.<Distributor>lambdaQuery()
            .eq(Distributor::getAccountId, req.getDistributorId())
            .last("limit 1"));
        if (distributor == null || !"ACTIVE".equals(distributor.getStatus())) {
            throw ErrorCode.WITHDRAW_NOT_ALLOWED.exception();
        }
        List<Commission> settleable = commissionMapper.selectList(Wrappers.<Commission>lambdaQuery()
            .eq(Commission::getDistributorId, req.getDistributorId())
            .eq(Commission::getStatus, "SETTLEABLE"));
        long available = settleable.stream().mapToLong(c -> nvl(c.getAmount())).sum();
        if (req.getAmount() <= 0 || req.getAmount() > available) {
            throw ErrorCode.WITHDRAW_NOT_ALLOWED.exception();
        }
        WithdrawApply apply = new WithdrawApply();
        apply.setApplyNo(generateNo("WD"));
        apply.setDistributorId(req.getDistributorId());
        apply.setAmount(req.getAmount());
        apply.setStatus("PENDING");
        apply.setChannelRemark(req.getChannelRemark());
        withdrawApplyMapper.insert(apply);
        return apply.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditWithdraw(WithdrawAuditReq req, Long auditorId, boolean pay) {
        WithdrawApply apply = withdrawApplyMapper.selectById(req.getId());
        if (apply == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        boolean approved = Boolean.TRUE.equals(req.getApproved());
        if (pay) {
            if (!"APPROVED".equals(apply.getStatus())) {
                throw ErrorCode.STATE_NOT_ALLOWED.exception();
            }
            withdrawApplyMapper.update(null, Wrappers.<WithdrawApply>lambdaUpdate()
                .set(WithdrawApply::getStatus, "PAID")
                .set(WithdrawApply::getPaidAt, LocalDateTime.now())
                .set(WithdrawApply::getAuditBy, auditorId)
                .eq(WithdrawApply::getId, apply.getId()));
            commissionMapper.update(null, Wrappers.<Commission>lambdaUpdate()
                .set(Commission::getStatus, "WITHDRAWN")
                .eq(Commission::getDistributorId, apply.getDistributorId())
                .eq(Commission::getStatus, "SETTLEABLE"));
            return;
        }
        if (!"PENDING".equals(apply.getStatus())) {
            throw ErrorCode.STATE_NOT_ALLOWED.exception();
        }
        withdrawApplyMapper.update(null, Wrappers.<WithdrawApply>lambdaUpdate()
            .set(WithdrawApply::getStatus, approved ? "APPROVED" : "REJECTED")
            .set(WithdrawApply::getAuditBy, auditorId)
            .set(WithdrawApply::getAuditAt, LocalDateTime.now())
            .set(WithdrawApply::getAuditRemark, req.getRemark())
            .eq(WithdrawApply::getId, apply.getId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditDistributor(DistributorAuditReq req, Long auditorId) {
        Distributor distributor = distributorMapper.selectById(req.getId());
        if (distributor == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        if (!"PENDING".equals(distributor.getStatus())) {
            throw ErrorCode.STATE_NOT_ALLOWED.exception();
        }
        boolean approved = Boolean.TRUE.equals(req.getApproved());
        distributorMapper.update(null, Wrappers.<Distributor>lambdaUpdate()
            .set(Distributor::getStatus, approved ? "ACTIVE" : "REJECTED")
            .set(Distributor::getAuditBy, auditorId)
            .set(Distributor::getAuditAt, LocalDateTime.now())
            .set(Distributor::getAuditRemark, req.getRemark())
            .eq(Distributor::getId, distributor.getId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void settleCommission(Long id) {
        Commission commission = commissionMapper.selectById(id);
        if (commission == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        if (!"PENDING".equals(commission.getStatus())) {
            throw ErrorCode.STATE_NOT_ALLOWED.exception();
        }
        commissionMapper.update(null, Wrappers.<Commission>lambdaUpdate()
            .set(Commission::getStatus, "SETTLEABLE")
            .set(Commission::getSettleAt, LocalDateTime.now())
            .eq(Commission::getId, id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pickupGroupbuyOrder(Long id, Long operatorId) {
        GroupbuyOrder groupbuyOrder = groupbuyOrderMapper.selectById(id);
        if (groupbuyOrder == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        if (!"WAIT_PICKUP".equals(groupbuyOrder.getStatus())) {
            throw ErrorCode.STATE_NOT_ALLOWED.exception();
        }
        groupbuyOrderMapper.update(null, Wrappers.<GroupbuyOrder>lambdaUpdate()
            .set(GroupbuyOrder::getStatus, ORDER_COMPLETED)
            .set(GroupbuyOrder::getPickupAt, LocalDateTime.now())
            .eq(GroupbuyOrder::getId, id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void retryCompensation(Long id) {
        TradeCompensation compensation = compensationMapper.selectById(id);
        if (compensation == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        compensationMapper.update(null, Wrappers.<TradeCompensation>lambdaUpdate()
            .set(TradeCompensation::getStatus, "DONE")
            .set(TradeCompensation::getLastRetryAt, LocalDateTime.now())
            .setSql("retry_count = retry_count + 1")
            .eq(TradeCompensation::getId, id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateGroupbuyStatus(Long id, String status) {
        GroupbuyActivity activity = groupbuyActivityMapper.selectById(id);
        if (activity == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        String target = StringUtils.isBlank(status) ? "" : status.toUpperCase();
        if (!"ON_SALE".equals(target) && !"OFF_SALE".equals(target) && !"SOLD_OUT".equals(target)) {
            throw ErrorCode.PARAM_INVALID.exception();
        }
        groupbuyActivityMapper.update(null, Wrappers.<GroupbuyActivity>lambdaUpdate()
            .set(GroupbuyActivity::getStatus, target)
            .eq(GroupbuyActivity::getId, id));
    }

    /**
     * 支付成功后发放订单权益。
     *
     * @param order 订单
     */
    private void grantOrderBenefits(Order order) {
        String type = order.getOrderType();
        if ("CARD".equals(type) || "MONTHLY".equals(type) || "SINGLE".equals(type)) {
            AssetProduct product = productMapper.selectById(order.getBizId());
            if (product == null) {
                throw ErrorCode.DATA_NOT_FOUND.exception();
            }
            assetOpsService.grant(order.getAccountId(), product.getAssetType(), product.getId(),
                product.getName(), product.getTotalQty(), product.getValidDays(), product.getDailyLimit(),
                order.getOrderNo());
        } else if ("RECHARGE".equals(type)) {
            RechargePlan plan = rechargePlanMapper.selectById(order.getBizId());
            if (plan == null) {
                throw ErrorCode.DATA_NOT_FOUND.exception();
            }
            assetOpsService.changeBalance(order.getAccountId(), order.getPayAmount(), "RECHARGE",
                "ORDER", order.getId(), "充值", "balance:RECHARGE:" + order.getId());
            if (plan.getGiftBalance() != null && plan.getGiftBalance() > 0) {
                assetOpsService.changeBalance(order.getAccountId(), plan.getGiftBalance(), "GIFT",
                    "ORDER", order.getId(), "充值赠送", "balance:GIFT:" + order.getId());
            }
            // 充值成功自动发放档位配置的赠送券，来源标记为充值
            for (Long templateId : parseCouponTemplateIds(plan.getGiftCouponIds())) {
                try {
                    CouponIssueReq couponReq = new CouponIssueReq();
                    couponReq.setTemplateId(templateId);
                    couponReq.setAccountId(order.getAccountId());
                    couponReq.setSource("RECHARGE");
                    issueCoupon(couponReq);
                } catch (Exception ex) {
                    // 赠券为附加权益，发放失败不影响充值结果
                    log.warn("充值赠送券发放失败，模板ID：{}，账号：{}", templateId, order.getAccountId(), ex);
                }
            }
        } else if ("TERM".equals(type)) {
            Long termId = order.getTermId() != null ? order.getTermId() : order.getBizId();
            ClassTerm term = termMapper.selectById(termId);
            if (term == null) {
                throw ErrorCode.DATA_NOT_FOUND.exception();
            }
            Course course = courseMapper.selectById(term.getCourseId());
            if (course == null) {
                throw ErrorCode.COURSE_NOT_AVAILABLE.exception();
            }
            int limit = term.getCapacity() != null
                ? term.getCapacity()
                : (course.getCapacity() == null ? 0 : course.getCapacity());
            int rows = termMapper.update(null, Wrappers.<ClassTerm>lambdaUpdate()
                .setSql("enrolled = enrolled + 1")
                .eq(ClassTerm::getId, termId)
                .apply("enrolled < {0}", limit));
            if (rows == 0) {
                throw ErrorCode.TERM_FULL.exception();
            }
            // 班期报名成功后，为该学员生成班期下全部课次的预约
            createTermBookings(order, termId);
        } else if ("GROUPBUY".equals(type)) {
            GroupbuyActivity activity = groupbuyActivityMapper.selectById(order.getBizId());
            if (activity == null) {
                throw ErrorCode.DATA_NOT_FOUND.exception();
            }
            int rows = groupbuyActivityMapper.update(null, Wrappers.<GroupbuyActivity>lambdaUpdate()
                .setSql("stock = stock - 1, sold = sold + 1")
                .eq(GroupbuyActivity::getId, activity.getId())
                .gt(GroupbuyActivity::getStock, 0));
            if (rows == 0) {
                throw ErrorCode.STOCK_INSUFFICIENT.exception();
            }
            createGroupbuyOrder(order, activity);
        }
        if (order.getCouponId() != null) {
            couponMapper.update(null, Wrappers.<Coupon>lambdaUpdate()
                .set(Coupon::getStatus, COUPON_USED)
                .set(Coupon::getUsedAt, LocalDateTime.now())
                .eq(Coupon::getId, order.getCouponId()));
        }
    }

    /**
     * 退班：撤销该学员在班期下尚未核销的课次预约，释放课次与班期名额。
     *
     * <p>已核销（COMPLETED）与已旷课（NO_SHOW）的预约保留，对应权益视为已消费；
     * 仅处理 BOOKED 状态，重复审核通过不会重复扣减。</p>
     *
     * @param order 订单
     */
    private void revokeTermBookings(Order order) {
        if (order == null || !"TERM".equals(order.getOrderType())) {
            return;
        }
        Long termId = order.getTermId() != null ? order.getTermId() : order.getBizId();
        if (termId == null) {
            return;
        }
        List<Booking> bookings = bookingMapper.selectList(Wrappers.<Booking>lambdaQuery()
            .eq(Booking::getTermId, termId)
            .eq(Booking::getAccountId, order.getAccountId())
            .eq(Booking::getStatus, BOOKING_BOOKED));
        for (Booking booking : bookings) {
            int rows = bookingMapper.update(null, Wrappers.<Booking>lambdaUpdate()
                .set(Booking::getStatus, BOOKING_CANCELLED)
                .set(Booking::getCancelAt, LocalDateTime.now())
                .set(Booking::getCancelType, CANCEL_TYPE_REFUND)
                .eq(Booking::getId, booking.getId())
                .eq(Booking::getStatus, BOOKING_BOOKED));
            if (rows > 0) {
                courseSessionMapper.update(null, Wrappers.<CourseSession>lambdaUpdate()
                    .setSql("booked = booked - 1")
                    .eq(CourseSession::getId, booking.getSessionId())
                    .gt(CourseSession::getBooked, 0));
            }
        }
        termMapper.update(null, Wrappers.<ClassTerm>lambdaUpdate()
            .setSql("enrolled = enrolled - 1")
            .eq(ClassTerm::getId, termId)
            .gt(ClassTerm::getEnrolled, 0));
    }

    /**
     * 班期报名成功后，为学员批量生成班期下各课次的预约。
     *
     * <p>按「班期 + 账号」判断是否已生成，保证重复支付回调幂等；
     * 课次名额不足时跳过该课次，不影响已生成的预约。</p>
     *
     * @param order  订单
     * @param termId 班期
     */
    private void createTermBookings(Order order, Long termId) {
        Long existed = bookingMapper.selectCount(Wrappers.<Booking>lambdaQuery()
            .eq(Booking::getTermId, termId)
            .eq(Booking::getAccountId, order.getAccountId()));
        if (existed != null && existed > 0) {
            return;
        }
        List<CourseSession> sessions = courseSessionMapper.selectList(Wrappers.<CourseSession>lambdaQuery()
            .eq(CourseSession::getTermId, termId)
            .ne(CourseSession::getStatus, "CANCELLED")
            .orderByAsc(CourseSession::getSessionDate)
            .orderByAsc(CourseSession::getStartTime));
        if (sessions.isEmpty()) {
            // 班期尚未排课，暂不生成；排课后需由运营补生成
            return;
        }
        for (CourseSession session : sessions) {
            int rows = courseSessionMapper.update(null, Wrappers.<CourseSession>lambdaUpdate()
                .setSql("booked = booked + 1")
                .eq(CourseSession::getId, session.getId())
                .apply("booked < capacity"));
            if (rows == 0) {
                continue;
            }
            Booking booking = new Booking();
            booking.setBookingNo(generateNo("BK"));
            booking.setCheckinCode(generateCheckinCode());
            booking.setAccountId(order.getAccountId());
            booking.setCourseId(session.getCourseId());
            booking.setSessionId(session.getId());
            booking.setTermId(termId);
            booking.setSessionDate(session.getSessionDate());
            booking.setRelatedId(order.getRelatedId());
            booking.setRelatedName(order.getRelatedName());
            booking.setSource("TERM");
            booking.setFreeFlag(0);
            booking.setStatus(BOOKING_BOOKED);
            booking.setIdemKey("TERM:" + order.getId() + ":" + session.getId());
            bookingMapper.insert(booking);
        }
    }

    /**
     * 生成 8 位数字核销码（全局唯一），冲突时重试。
     *
     * @return 核销码
     */
    private String generateCheckinCode() {
        for (int i = 0; i < 10; i++) {
            String code = String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
            Long count = bookingMapper.selectCount(Wrappers.<Booking>lambdaQuery()
                .eq(Booking::getCheckinCode, code));
            if (count == null || count == 0) {
                return code;
            }
        }
        throw ErrorCode.SYSTEM_BUSY.exception();
    }

    /**
     * 创建团购订单。
     *
     * @param order    订单
     * @param activity 团购活动
     */
    private void createGroupbuyOrder(Order order, GroupbuyActivity activity) {
        GroupbuyOrder groupbuyOrder = new GroupbuyOrder();
        groupbuyOrder.setOrderNo("GB" + order.getOrderNo());
        groupbuyOrder.setAccountId(order.getAccountId());
        groupbuyOrder.setActivityId(activity.getId());
        groupbuyOrder.setMode("SINGLE".equals(activity.getMode()) ? "SINGLE" : "GROUP");
        groupbuyOrder.setQty(order.getQty());
        groupbuyOrder.setGoodsAmount(order.getGoodsAmount());
        groupbuyOrder.setCouponDiscount(order.getCouponDiscount());
        groupbuyOrder.setBalanceDeduct(order.getBalanceDeduct());
        groupbuyOrder.setPayAmount(order.getPayAmount());
        groupbuyOrder.setPickupPoint(activity.getPickupPoint());
        if ("SINGLE".equals(groupbuyOrder.getMode())) {
            groupbuyOrder.setStatus("WAIT_PICKUP");
        } else {
            GroupbuyGroup group = new GroupbuyGroup();
            group.setGroupNo(generateNo("GP"));
            group.setActivityId(activity.getId());
            group.setLeaderAccountId(order.getAccountId());
            group.setRequiredSize(activity.getGroupSize() == null ? 2 : activity.getGroupSize());
            group.setJoinedSize(1);
            group.setStatus("GROUPING");
            int hours = activity.getDeadlineHours() == null ? 24 : activity.getDeadlineHours();
            group.setExpireAt(LocalDateTime.now().plusHours(hours));
            groupbuyGroupMapper.insert(group);
            groupbuyOrder.setGroupId(group.getId());
            groupbuyOrder.setStatus("PENDING_GROUP");
        }
        groupbuyOrderMapper.insert(groupbuyOrder);
    }

    /**
     * 空值转 0。
     *
     * @param value 值
     * @return 非空值
     */
    private long nvl(Long value) {
        return value == null ? 0L : value;
    }

    /**
     * 生成业务单号。
     *
     * @param prefix 前缀
     * @return 单号
     */
    private String generateNo(String prefix) {
        return prefix + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
            + ThreadLocalRandom.current().nextInt(1000, 10000);
    }

}
