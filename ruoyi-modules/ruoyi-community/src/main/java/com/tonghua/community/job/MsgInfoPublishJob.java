package com.tonghua.community.job;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import com.tonghua.community.module.notify.service.MsgInfoService;

/**
 * 消息定时发布任务。
 *
 * <p>每分钟扫描一次状态为「待发布」且定时发送时间已到的消息，转为「已发布」。</p>
 *
 * @author tonghua
 */
@Component
@RequiredArgsConstructor
public class MsgInfoPublishJob {

    private static final Logger log = LoggerFactory.getLogger(MsgInfoPublishJob.class);

    private final MsgInfoService msgInfoService;

    @Scheduled(cron = "0 * * * * ?")
    public void publishDueMessages() {
        try {
            msgInfoService.publishDue();
        } catch (Exception e) {
            log.error("[MsgInfoPublishJob] 定时发布消息执行异常", e);
        }
    }

}
