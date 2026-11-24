package com.tonghua.community.module.trade.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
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

import java.util.List;

/**
 * 交易业务服务。
 *
 * @author tonghua
 */
public interface TradeBizService {

    /**
     * 创建订单。
     *
     * @param req 下单请求
     * @return 订单主键
     */
    Long createOrder(OrderCreateReq req);

    /**
     * 支付订单（模拟支付成功）。
     *
     * @param orderId   订单主键
     * @param accountId 账号
     */
    void payOrder(Long orderId, Long accountId);

    /**
     * 取消订单。
     *
     * @param orderId   订单主键
     * @param accountId 账号
     */
    void cancelOrder(Long orderId, Long accountId);

    /**
     * 分页查询我的订单。
     *
     * @param accountId 账号
     * @param status    状态，可为空
     * @param pageQuery 分页参数
     * @return 订单分页结果
     */
    PageResult<OrderVO> pageMy(Long accountId, String status, PageQuery pageQuery);

    /**
     * 申请退款。
     *
     * @param req 退款申请
     * @return 退款单主键
     */
    Long applyRefund(OrderRefundApplyReq req);

    /**
     * 审核退款。
     *
     * @param req 审核请求
     */
    void auditRefund(RefundAuditReq req);

    /**
     * 发放优惠券。
     *
     * @param req 发券请求
     * @return 用户券主键
     */
    Long issueCoupon(CouponIssueReq req);

    /**
     * 批量发放优惠券。
     *
     * @param req 批量发券请求
     * @return 实际发放数量
     */
    int issueCouponBatch(CouponBatchIssueReq req);

    /**
     * 用户自助领取优惠券。
     *
     * @param templateId 券模板
     * @param accountId  领取账号
     * @return 用户券主键
     */
    Long claimCoupon(Long templateId, Long accountId);

    /**
     * 查询当前用户可领取的券模板。
     *
     * @param accountId 账号
     * @return 可领取列表
     */
    List<CouponClaimableVO> listClaimable(Long accountId);

    /**
     * 新用户注册自动发放新人券。
     *
     * @param accountId 新账号
     */
    void issueNewUserCoupons(Long accountId);

    /**
     * 邀请新人奖励：给邀请人发放邀请券。
     *
     * @param inviterId 邀请人
     * @param inviteeId 新注册用户
     * @return 发放数量
     */
    int issueInviteCoupons(Long inviterId, Long inviteeId);

    /**
     * 提交提现申请。
     *
     * @param req 申请信息
     * @return 申请主键
     */
    Long submitWithdraw(WithdrawSubmitReq req);

    /**
     * 审核提现并打款。
     *
     * @param req       审核信息
     * @param auditorId 审核人
     * @param pay       是否直接打款
     */
    void auditWithdraw(WithdrawAuditReq req, Long auditorId, boolean pay);

    /**
     * 审核分销员。
     *
     * @param req       审核信息
     * @param auditorId 审核人
     */
    void auditDistributor(DistributorAuditReq req, Long auditorId);

    /**
     * 佣金转可提现。
     *
     * @param id 佣金主键
     */
    void settleCommission(Long id);

    /**
     * 团购订单自提核销。
     *
     * @param id         团购订单主键
     * @param operatorId 操作人
     */
    void pickupGroupbuyOrder(Long id, Long operatorId);

    /**
     * 重试交易补偿。
     *
     * @param id 补偿记录主键
     */
    void retryCompensation(Long id);

    /**
     * 修改团购活动状态。
     *
     * @param id     活动主键
     * @param status 目标状态
     */
    void updateGroupbuyStatus(Long id, String status);

}
