package com.tonghua.community.module.sysconfig.service;

/**
 * 业务参数与任务日志服务。
 *
 * @author tonghua
 */
public interface SysConfigBizService {

    /**
     * 读取参数值。
     *
     * @param key 参数键
     * @return 参数值
     */
    String getValue(String key);

    /**
     * 标记任务失败已修复。
     *
     * @param id 记录主键
     */
    void markJobFixed(Long id);

}
