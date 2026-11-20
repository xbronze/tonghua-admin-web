package com.tonghua.community.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 桐花业务模块定时任务配置。
 *
 * <p>启用 Spring 调度，支持本模块内基于 {@code @Scheduled} 的本地定时任务
 * （如课次结束自动标记旷课）。与框架 SnailJob 互不冲突：SnailJob 未启用时，
 * 本地调度仍可独立运行。</p>
 *
 * @author tonghua
 */
@Configuration
@EnableScheduling
public class CommunityJobConfig {
}
