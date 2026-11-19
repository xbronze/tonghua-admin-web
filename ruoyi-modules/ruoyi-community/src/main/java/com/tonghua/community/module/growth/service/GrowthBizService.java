package com.tonghua.community.module.growth.service;

import com.tonghua.community.module.growth.api.dto.CollectReplyReq;
import com.tonghua.community.module.growth.api.dto.CollectSubmitCreateReq;

import java.time.LocalDate;

/**
 * 需求采集与统计业务服务。
 *
 * @author tonghua
 */
public interface GrowthBizService {

    /**
     * 提交需求采集。
     *
     * @param req 提交请求
     * @return 提交记录主键
     */
    Long submitCollect(CollectSubmitCreateReq req);

    /**
     * 回复需求采集。
     *
     * @param req 回复请求
     */
    void replyCollect(CollectReplyReq req);

    /**
     * 关闭采集活动。
     *
     * @param id 活动主键
     */
    void closeCollectActivity(Long id);

    /**
     * 生成经营日报。
     *
     * @param date        统计日期
     * @param communityId 社区，可为空（全站）
     */
    void generateStatDaily(LocalDate date, Long communityId);

}
