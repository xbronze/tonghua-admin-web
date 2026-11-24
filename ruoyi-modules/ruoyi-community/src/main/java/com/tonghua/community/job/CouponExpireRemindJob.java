package com.tonghua.community.job;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import com.tonghua.community.module.notify.api.dto.PersonalMsgReq;
import com.tonghua.community.module.notify.entity.MsgTemplate;
import com.tonghua.community.module.notify.mapper.MsgTemplateMapper;
import com.tonghua.community.module.notify.service.MsgInfoService;
import com.tonghua.community.module.trade.entity.Coupon;
import com.tonghua.community.module.trade.entity.CouponTemplate;
import com.tonghua.community.module.trade.mapper.CouponMapper;
import com.tonghua.community.module.trade.mapper.CouponTemplateMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 优惠券当天到期提醒定时任务。
 *
 * <p>默认每天 20:00 扫描当天到期且未使用的优惠券，向持券居民发送端内消息提醒
 * 「优惠券今晚到期」。可通过配置项调整：</p>
 * <ul>
 *   <li>{@code coupon.expire-remind.enabled}：是否启用，默认 true</li>
 *   <li>{@code coupon.expire-remind.cron}：cron 表达式，默认每天 20:00</li>
 * </ul>
 *
 * <p>消息标题、内容与跳转地址优先取事件编码为 {@code COUPON_EXPIRE} 的消息模板；
 * 模板不存在时使用内置文案，模板关闭时不再发送。</p>
 *
 * @author tonghua
 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "coupon.expire-remind", name = "enabled",
    havingValue = "true", matchIfMissing = true)
public class CouponExpireRemindJob {

    private static final Logger log = LoggerFactory.getLogger(CouponExpireRemindJob.class);

    private static final String COUPON_UNUSED = "UNUSED";
    private static final String EVENT_CODE = "COUPON_EXPIRE";
    private static final String DEFAULT_TITLE = "优惠券今晚到期";
    private static final String DEFAULT_CONTENT =
        "您的「{couponName}」优惠券（{amount}）将于今晚 {validTo} 到期，请尽快使用。";
    private static final String DEFAULT_JUMP_URL = "/pages/coupon/index";
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private final CouponMapper couponMapper;
    private final CouponTemplateMapper couponTemplateMapper;
    private final MsgTemplateMapper msgTemplateMapper;
    private final MsgInfoService msgInfoService;

    @Scheduled(cron = "${coupon.expire-remind.cron:0 0 20 * * ?}")
    public void remindExpiringCoupons() {
        try {
            MsgTemplate template = msgTemplateMapper.selectOne(Wrappers.<MsgTemplate>lambdaQuery()
                .eq(MsgTemplate::getEventCode, EVENT_CODE)
                .last("limit 1"));
            if (template != null && (template.getEnabledFlag() == null || template.getEnabledFlag() == 0)) {
                log.info("[CouponExpireRemindJob] 消息模板已关闭，跳过本次提醒");
                return;
            }
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime dayEnd = LocalDate.now().plusDays(1).atStartOfDay();
            List<Coupon> coupons = couponMapper.selectList(Wrappers.<Coupon>lambdaQuery()
                .eq(Coupon::getStatus, COUPON_UNUSED)
                .ge(Coupon::getValidTo, now)
                .lt(Coupon::getValidTo, dayEnd)
                .orderByAsc(Coupon::getValidTo));
            if (coupons.isEmpty()) {
                return;
            }
            Map<Long, String> templateNames = loadTemplateNames(coupons);
            String titleTpl = template == null || StringUtils.isBlank(template.getTitle())
                ? DEFAULT_TITLE : template.getTitle();
            String contentTpl = template == null || StringUtils.isBlank(template.getContentTpl())
                ? DEFAULT_CONTENT : template.getContentTpl();
            String jumpUrl = template == null || StringUtils.isBlank(template.getJumpUrl())
                ? DEFAULT_JUMP_URL : template.getJumpUrl();
            int sent = 0;
            for (Coupon coupon : coupons) {
                try {
                    sendRemind(coupon, templateNames.get(coupon.getTemplateId()),
                        titleTpl, contentTpl, jumpUrl);
                    sent++;
                } catch (Exception ex) {
                    log.warn("[CouponExpireRemindJob] 券到期提醒发送失败，券ID：{}，账号：{}",
                        coupon.getId(), coupon.getAccountId(), ex);
                }
            }
            log.info("[CouponExpireRemindJob] 券到期提醒完成，共处理 {} 张券，成功 {} 条", coupons.size(), sent);
        } catch (Exception e) {
            log.error("[CouponExpireRemindJob] 券到期提醒任务执行异常", e);
        }
    }

    /**
     * 批量查询券模板名称，避免逐条查询。
     *
     * @param coupons 当天到期的券
     * @return 模板 ID 与名称映射
     */
    private Map<Long, String> loadTemplateNames(List<Coupon> coupons) {
        Set<Long> templateIds = coupons.stream()
            .map(Coupon::getTemplateId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        if (templateIds.isEmpty()) {
            return Map.of();
        }
        return couponTemplateMapper.selectBatchIds(templateIds).stream()
            .collect(Collectors.toMap(CouponTemplate::getId, CouponTemplate::getName));
    }

    /**
     * 发送单张券的到期提醒。
     *
     * @param coupon        用户券
     * @param templateName  券模板名称
     * @param titleTpl      标题模板
     * @param contentTpl    内容模板
     * @param jumpUrl       跳转地址
     */
    private void sendRemind(Coupon coupon, String templateName,
                            String titleTpl, String contentTpl, String jumpUrl) {
        String couponName = StringUtils.isBlank(templateName) ? "优惠券" : templateName;
        String amount = couponAmountText(coupon);
        String validTo = coupon.getValidTo() == null ? "" : coupon.getValidTo().format(TIME_FORMATTER);
        PersonalMsgReq req = new PersonalMsgReq();
        req.setAccountId(coupon.getAccountId());
        req.setEventCode(EVENT_CODE);
        req.setTitle(render(titleTpl, couponName, amount, validTo));
        req.setContent(render(contentTpl, couponName, amount, validTo));
        req.setJumpUrl(jumpUrl);
        req.setBizType("COUPON");
        req.setBizId(coupon.getId());
        msgInfoService.sendPersonal(req);
    }

    /**
     * 券面额或折扣文案。
     *
     * @param coupon 用户券
     * @return 面额文案
     */
    private String couponAmountText(Coupon coupon) {
        if ("DISCOUNT".equals(coupon.getCouponType()) && coupon.getDiscountRate() != null) {
            return coupon.getDiscountRate().multiply(BigDecimal.TEN).stripTrailingZeros().toPlainString() + "折";
        }
        if (coupon.getFaceValue() != null) {
            return "¥" + BigDecimal.valueOf(coupon.getFaceValue())
                .movePointLeft(2).stripTrailingZeros().toPlainString();
        }
        return "优惠券";
    }

    /**
     * 渲染消息模板占位符。
     *
     * @param tpl        模板
     * @param couponName 券名称
     * @param amount     面额文案
     * @param validTo    到期时刻
     * @return 渲染结果
     */
    private String render(String tpl, String couponName, String amount, String validTo) {
        return tpl.replace("{couponName}", couponName)
            .replace("{amount}", amount)
            .replace("{validTo}", validTo);
    }

}
