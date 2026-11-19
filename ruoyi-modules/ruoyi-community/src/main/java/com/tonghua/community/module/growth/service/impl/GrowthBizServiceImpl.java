package com.tonghua.community.module.growth.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.utils.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.tonghua.community.common.enums.ErrorCode;
import com.tonghua.community.module.account.entity.Account;
import com.tonghua.community.module.account.mapper.AccountMapper;
import com.tonghua.community.module.booking.entity.Booking;
import com.tonghua.community.module.booking.entity.CheckinRecord;
import com.tonghua.community.module.booking.mapper.BookingMapper;
import com.tonghua.community.module.booking.mapper.CheckinRecordMapper;
import com.tonghua.community.module.growth.api.dto.CollectReplyReq;
import com.tonghua.community.module.growth.api.dto.CollectSubmitCreateReq;
import com.tonghua.community.module.growth.entity.CollectActivity;
import com.tonghua.community.module.growth.entity.CollectSubmit;
import com.tonghua.community.module.growth.entity.StatDaily;
import com.tonghua.community.module.growth.mapper.CollectActivityMapper;
import com.tonghua.community.module.growth.mapper.CollectSubmitMapper;
import com.tonghua.community.module.growth.mapper.StatDailyMapper;
import com.tonghua.community.module.growth.service.GrowthBizService;
import com.tonghua.community.module.trade.entity.Commission;
import com.tonghua.community.module.trade.entity.Order;
import com.tonghua.community.module.trade.entity.OrderRefund;
import com.tonghua.community.module.trade.mapper.CommissionMapper;
import com.tonghua.community.module.trade.mapper.OrderMapper;
import com.tonghua.community.module.trade.mapper.OrderRefundMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 需求采集与统计业务服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class GrowthBizServiceImpl implements GrowthBizService {

    private static final String SUBMIT_SUBMITTED = "SUBMITTED";
    private static final String SUBMIT_REPLIED = "REPLIED";
    private static final String SUBMIT_ADOPTED = "ADOPTED";

    private final CollectActivityMapper activityMapper;
    private final CollectSubmitMapper submitMapper;
    private final StatDailyMapper statDailyMapper;
    private final OrderMapper orderMapper;
    private final OrderRefundMapper refundMapper;
    private final BookingMapper bookingMapper;
    private final CheckinRecordMapper checkinRecordMapper;
    private final AccountMapper accountMapper;
    private final CommissionMapper commissionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitCollect(CollectSubmitCreateReq req) {
        if (req.getActivityId() != null) {
            CollectActivity activity = activityMapper.selectById(req.getActivityId());
            if (activity == null) {
                throw ErrorCode.DATA_NOT_FOUND.exception();
            }
            if ("CLOSED".equals(activity.getStatus()) || activity.getDeadline().isBefore(LocalDateTime.now())) {
                throw ErrorCode.COLLECT_CLOSED.exception();
            }
            Long duplicate = submitMapper.selectCount(Wrappers.<CollectSubmit>lambdaQuery()
                .eq(CollectSubmit::getActivityId, req.getActivityId())
                .eq(CollectSubmit::getAccountId, req.getAccountId()));
            if (duplicate != null && duplicate > 0) {
                throw ErrorCode.COLLECT_REPEAT_SUBMIT.exception();
            }
        }
        CollectSubmit submit = new CollectSubmit();
        submit.setActivityId(req.getActivityId());
        submit.setAccountId(req.getAccountId());
        submit.setSubmitType(req.getSubmitType());
        submit.setTitle(req.getTitle());
        submit.setContent(req.getContent());
        submit.setImages(req.getImages());
        submit.setStatus(SUBMIT_SUBMITTED);
        submit.setNotifiedFlag(0);
        submitMapper.insert(submit);
        return submit.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void replyCollect(CollectReplyReq req) {
        CollectSubmit submit = submitMapper.selectById(req.getId());
        if (submit == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        if (SUBMIT_ADOPTED.equals(submit.getStatus())) {
            throw ErrorCode.STATE_NOT_ALLOWED.exception();
        }
        String status = req.getAdoptCourseId() != null ? SUBMIT_ADOPTED : SUBMIT_REPLIED;
        submitMapper.update(null, Wrappers.<CollectSubmit>lambdaUpdate()
            .set(CollectSubmit::getStatus, status)
            .set(CollectSubmit::getReplyContent, req.getReplyContent())
            .set(CollectSubmit::getReplyBy, req.getReplyBy())
            .set(CollectSubmit::getReplyAt, LocalDateTime.now())
            .set(CollectSubmit::getAdoptCourseId, req.getAdoptCourseId())
            .eq(CollectSubmit::getId, submit.getId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeCollectActivity(Long id) {
        CollectActivity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        activityMapper.update(null, Wrappers.<CollectActivity>lambdaUpdate()
            .set(CollectActivity::getStatus, "CLOSED")
            .eq(CollectActivity::getId, id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void generateStatDaily(LocalDate date, Long communityId) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = start.plusDays(1);
        var orderWrapper = Wrappers.<Order>lambdaQuery()
            .in(Order::getStatus, "PAID", "COMPLETED")
            .ge(Order::getPaidAt, start)
            .lt(Order::getPaidAt, end)
            .eq(communityId != null, Order::getCommunityId, communityId);
        var orders = orderMapper.selectList(orderWrapper);
        long revenue = orders.stream().mapToLong(o -> o.getPayAmount() == null ? 0L : o.getPayAmount()).sum();
        var refunds = refundMapper.selectList(Wrappers.<OrderRefund>lambdaQuery()
            .eq(OrderRefund::getStatus, "SUCCESS")
            .ge(OrderRefund::getRefundedAt, start)
            .lt(OrderRefund::getRefundedAt, end));
        long refundAmount = refunds.stream()
            .mapToLong(r -> r.getRefundAmount() == null ? 0L : r.getRefundAmount()).sum();
        Long bookingCount = bookingMapper.selectCount(Wrappers.<Booking>lambdaQuery()
            .ge(Booking::getCreatedAt, start)
            .lt(Booking::getCreatedAt, end));
        Long checkinCount = checkinRecordMapper.selectCount(Wrappers.<CheckinRecord>lambdaQuery()
            .ge(CheckinRecord::getCheckinAt, start)
            .lt(CheckinRecord::getCheckinAt, end));
        Long newAccountCount = accountMapper.selectCount(Wrappers.<Account>lambdaQuery()
            .ge(Account::getCreatedAt, start)
            .lt(Account::getCreatedAt, end));
        var commissions = commissionMapper.selectList(Wrappers.<Commission>lambdaQuery()
            .ge(Commission::getCreatedAt, start)
            .lt(Commission::getCreatedAt, end)
            .ne(Commission::getStatus, "INVALID"));
        long commissionAmount = commissions.stream()
            .mapToLong(c -> c.getAmount() == null ? 0L : c.getAmount()).sum();
        StatDaily stat = statDailyMapper.selectOne(Wrappers.<StatDaily>lambdaQuery()
            .eq(StatDaily::getStatDate, date)
            .eq(communityId != null, StatDaily::getCommunityId, communityId)
            .isNull(communityId == null, StatDaily::getCommunityId)
            .last("limit 1"));
        boolean create = stat == null;
        if (create) {
            stat = new StatDaily();
            stat.setStatDate(date);
            stat.setCommunityId(communityId);
        }
        stat.setRevenueAmount(revenue);
        stat.setRefundAmount(refundAmount);
        stat.setOrderCount(orders.size());
        stat.setBookingCount(bookingCount == null ? 0 : bookingCount.intValue());
        stat.setCheckinCount(checkinCount == null ? 0 : checkinCount.intValue());
        stat.setNewAccountCount(newAccountCount == null ? 0 : newAccountCount.intValue());
        stat.setCommissionAmount(commissionAmount);
        if (create) {
            statDailyMapper.insert(stat);
        } else {
            statDailyMapper.update(null, Wrappers.<StatDaily>lambdaUpdate()
                .set(StatDaily::getRevenueAmount, revenue)
                .set(StatDaily::getRefundAmount, refundAmount)
                .set(StatDaily::getOrderCount, orders.size())
                .set(StatDaily::getBookingCount, stat.getBookingCount())
                .set(StatDaily::getCheckinCount, stat.getCheckinCount())
                .set(StatDaily::getNewAccountCount, stat.getNewAccountCount())
                .set(StatDaily::getCommissionAmount, commissionAmount)
                .eq(StatDaily::getId, stat.getId()));
        }
    }

}
