package com.tonghua.community.job;

import com.tonghua.community.module.booking.service.BookingBizService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 课次结束自动标记旷课定时任务。
 *
 * <p>默认每 5 分钟扫描一次：将已结束课次中未签到的预约置为 NO_SHOW 并结算权益（不退额度）。
 * 可通过配置项调整：</p>
 * <ul>
 *   <li>{@code booking.no-show.enabled}：是否启用，默认 true</li>
 *   <li>{@code booking.no-show.cron}：cron 表达式，默认每 5 分钟执行一次</li>
 * </ul>
 *
 * @author tonghua
 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "booking.no-show", name = "enabled",
    havingValue = "true", matchIfMissing = true)
public class BookingNoShowJob {

    private static final Logger log = LoggerFactory.getLogger(BookingNoShowJob.class);

    private final BookingBizService bookingBizService;

    @Scheduled(cron = "${booking.no-show.cron:0 */5 * * * *}")
    public void markNoShow() {
        try {
            int count = bookingBizService.markNoShowForEndedSessions();
            if (count > 0) {
                log.info("[NoShowJob] 已结束课次标记旷课完成，本次处理 {} 条预约", count);
            }
        } catch (Exception e) {
            log.error("[NoShowJob] 标记旷课任务执行异常", e);
        }
    }
}
